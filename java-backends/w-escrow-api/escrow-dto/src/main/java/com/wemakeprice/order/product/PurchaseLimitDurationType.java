package com.wemakeprice.order.product;

import lombok.Getter;

@Getter
public enum PurchaseLimitDurationType {

    /* 구매 제한 타입 */
    ORDER("O"), // 1회 구매시 제한
    PERIOD("P"); // 기간 제한

    private final String code;

    PurchaseLimitDurationType(String code) {
        this.code = code;
    }

    public boolean isType(String purchaseLimitDurationCode) {
        return this.code.equals(purchaseLimitDurationCode);
    }
}
