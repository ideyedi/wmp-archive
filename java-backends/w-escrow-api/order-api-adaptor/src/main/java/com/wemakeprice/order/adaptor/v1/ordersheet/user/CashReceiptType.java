package com.wemakeprice.order.adaptor.v1.ordersheet.user;

import org.springframework.util.ObjectUtils;

/**
 * 현금영수증 요청 타입
 */
public enum CashReceiptType {
    M,      // 휴대폰번호
    C,      // 현금영수증 카드번호
    V;       // 사업자번호

    public static CashReceiptType from(String name) {
        if (ObjectUtils.isEmpty(name)) {
            return null;
        } else {
            return CashReceiptType.valueOf(name);
        }
    }
}
