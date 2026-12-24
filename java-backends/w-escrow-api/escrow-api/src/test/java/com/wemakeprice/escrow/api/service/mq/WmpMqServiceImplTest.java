package com.wemakeprice.escrow.api.service.mq;

import com.wemakeprice.escrow.api.config.mq.WmpRabbitMqProperties;
import com.wemakeprice.escrow.api.mapper.order.MqMapper;
import com.wemakeprice.escrow.api.service.notification.MessageMailService;
import com.wemakeprice.escrow.api.service.order.product.ApiRequestService;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.order.mq.WmpMqDataInfo;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

/**
 * todo : receiveMq 부분을 리팩토링 후 테스트 케이스를 추가해야 함. by naru
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class WmpMqServiceImplTest {
    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private MqMapper mqMapper;

    @Mock
    private ApiRequestService apiRequestService;

    @Mock
    private UserInfoService userInfoService;

    @Mock
    private MessageMailService messageMailService;

    @Mock
    private WmpRabbitMqProperties wmpRabbitMqProperties;
    @InjectMocks
    private WmpMqService wmpMqService;

    @Test
    public void Mq발행() {
        //given
        String exchangeName = "ExchangeName";
        String routingKey = "RoutingKey";
        WmpMqDataInfo mqDataInfo = new WmpMqDataInfo();
        mqDataInfo.setPurchase(new Purchase());
        given(wmpRabbitMqProperties.getExchangeName()).willReturn(exchangeName);
        given(wmpRabbitMqProperties.getRoutingKey()).willReturn(routingKey);

        //when
        wmpMqService.sendMq(mqDataInfo);

        //then
        verify(wmpRabbitMqProperties).getExchangeName();
        verify(wmpRabbitMqProperties).getRoutingKey();
        verify(rabbitTemplate).convertAndSend(exchangeName, routingKey, mqDataInfo);
    }

    @Test
    public void MQ발행시_문제가_있더라도_예외가_발생하지_않음() {
        //given
        WmpMqDataInfo mqDataInfo = new WmpMqDataInfo();
        mqDataInfo.setPurchase(new Purchase());
        doThrow(new AmqpException("test")).when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(WmpMqDataInfo.class));

        //when
        wmpMqService.sendMq(mqDataInfo);
    }
}
