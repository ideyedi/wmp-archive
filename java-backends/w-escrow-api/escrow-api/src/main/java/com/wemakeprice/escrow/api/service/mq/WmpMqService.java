package com.wemakeprice.escrow.api.service.mq;

import com.wemakeprice.escrow.api.config.mq.RabbitMqConfig;
import com.wemakeprice.escrow.api.config.mq.WmpRabbitMqProperties;
import com.wemakeprice.escrow.common.dto.order.mq.WmpMqDataInfo;
import com.wemakeprice.escrow.domain.order.create.OrderCreatePostProcessDelegator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;

import static com.wemakeprice.order.LogMarker.ORDER_CREATE_STEP;

@Slf4j
@RequiredArgsConstructor
@Service("WmpMqService")
@Import({RabbitMqConfig.class})
public class WmpMqService {

    private final RabbitTemplate rabbitTemplate;
    private final WmpRabbitMqProperties wmpRabbitMqProperties;
    private final OrderCreatePostProcessDelegator orderCreatePostProcessDelegator;

    public void sendMq(WmpMqDataInfo mqDataInfo) {
        try {
            log.info(ORDER_CREATE_STEP, "sendMq Call - purchaseNo:{}", mqDataInfo.getPurchase().getPurchaseNo());
            final String exchangeName = wmpRabbitMqProperties.getExchangeName();
            final String routeKey = wmpRabbitMqProperties.getRoutingKey();
            rabbitTemplate.convertAndSend(exchangeName, routeKey, mqDataInfo);
        } catch (Exception e) {
            log.error("sendMq Error - purchaseNo:{}", mqDataInfo.getPurchase().getPurchaseNo(), e);
        }
    }

    @RabbitListener(queues = "${mq.wmp.queueName}")
    public void receiveMq(WmpMqDataInfo mqDataInfo) {
        try {
            log.info(ORDER_CREATE_STEP, "receiveMq Call - purchaseNo:{}", mqDataInfo.getPurchase().getPurchaseNo());
            orderCreatePostProcessDelegator.process(mqDataInfo);
        } catch (Exception e) {
            log.error("receiveMq Error - purchaseNo:{}", mqDataInfo.getPurchase().getPurchaseNo(), e);
        }
    }
}
