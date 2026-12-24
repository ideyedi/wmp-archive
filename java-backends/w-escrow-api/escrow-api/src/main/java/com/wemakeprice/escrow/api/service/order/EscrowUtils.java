package com.wemakeprice.escrow.api.service.order;

import static com.wemakeprice.order.LogMarker.V_BANK;

import com.wemakeprice.escrow.api.config.properties.AccessAllowIpProperties;
import com.wemakeprice.escrow.common.dto.order.manage.OrderSetManage;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

/**
 * ESCROW Utils.
 */
@Slf4j
@RequiredArgsConstructor
@Service
@Configuration
public class EscrowUtils {

    /**
     * MQ 사용여부 코드
     */
    public static final String MQ_USE_YN = "MQ_USE_YN";
    /**
     * 포인트 노출 여부 코드
     */
    public static final String IS_POINT_DISPLAY = "IS_POINT_DISPLAY";

    private final OrderSetManageService orderSetmanageService;
    private final AccessAllowIpProperties accessAllowIpProperties;

    @Value("${mq.enabled}")
    private boolean mqEnabled;


    public OrderSetManage getOrderSetManage(String setCd) {

        try {
            OrderSetManage orderSetManage = new OrderSetManage();
            orderSetManage.setSetCd(setCd);

            return orderSetmanageService.selectOrderSetManage(orderSetManage);

        } catch (Exception e) {
            log.error("getOrderSetManage error:", e);
            return null;
        }
    }

    public List<OrderSetManage> getOrderSetManageList(List<String> setCdList) {
        List<OrderSetManage> orderSetManageList = new ArrayList<>();
        try {
            orderSetManageList = orderSetmanageService.selectOrderSetManageList(setCdList);
        } catch (Exception e) {
            log.error("getOrderSetManageList error:", e);
        }
        return orderSetManageList;
    }

    /**
     * mq사용여부
     * 서버와 관리테이블 설정정보 모두 true인경우 true리턴
     */
    public boolean isMqUseYn() {

        OrderSetManage orderSetManage = getOrderSetManage(MQ_USE_YN);
        if (orderSetManage == null) {
            return false;
        }

        // 서버와 관리테이블 설정값(setVal) 모두 true인경우
        return mqEnabled && "Y".equalsIgnoreCase(orderSetManage.getSetVal());
    }

    /**
     * 접근허용 IP체크 Util
     */
    public boolean isAccessAllow(String accessType, String accessIp) {

        try {
            // payment 결제서버
            if ("payment".equals(accessType)) {
                log.info(V_BANK, "payment AccessAllowIp: {}", accessAllowIpProperties.getPayment());
                return accessAllowIpProperties.getPayment().stream().anyMatch(p -> p.equals(accessIp));
            }

        } catch (Exception e) {
            log.info(V_BANK, "IS_ACCESS_ALLOW_IP error:", e);
        }
        return false;
    }
}
