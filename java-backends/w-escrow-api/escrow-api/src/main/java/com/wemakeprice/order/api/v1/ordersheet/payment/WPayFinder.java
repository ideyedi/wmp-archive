package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.config.properties.WPayProperties;
import com.wemakeprice.escrow.api.mapper.order.PolicyMapper;
import com.wemakeprice.order.api.v1.ordersheet.payment.wpay.WonderMidCondition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Slf4j
@Service
@RequiredArgsConstructor
public class WPayFinder {
    private final PolicyMapper policyMapper;
    private final WPayProperties wPayProperties;

    /**
     * 주문서 진입 - 위메프페이 API 호출시 사용할 상점ID를 조회한다.
     * @param wonderMidCondition
     * @return
     */
    public String findWonderMid(WonderMidCondition wonderMidCondition) {
        try {
            return Optional.ofNullable(policyMapper.selectWonderMid(wonderMidCondition))
                    .filter(StringUtils::isNotBlank)
                    .orElse(wPayProperties.getDefaultServiceId());
        }catch (Exception e){
            log.warn("WonderMidCondition : {}", wonderMidCondition, e);
            return wPayProperties.getDefaultServiceId();
        }
    }
}
