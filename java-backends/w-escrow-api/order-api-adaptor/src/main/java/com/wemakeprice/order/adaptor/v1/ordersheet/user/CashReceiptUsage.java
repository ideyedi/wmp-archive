package com.wemakeprice.order.adaptor.v1.ordersheet.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

/**
 * 현금영수증 요청용도
 */
@Slf4j
public enum CashReceiptUsage {
    RP,     // 개인소득공제용
    RS,     // 사업자증빙용
    RN,     // 신청안함(자진발급)
    NO;     // 미발급

    public static CashReceiptUsage from(String name) {
        try {
            return StringUtils.hasText(name) ? CashReceiptUsage.valueOf(name) : null;

        } catch (Exception e) {
            log.warn("CashReceiptUsage Convert Error. input : {}", name, e);
            return null;
        }
    }
}
