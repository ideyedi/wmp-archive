package com.wemakeprice.escrow.common.dto.common;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum PaymentAttr {
    CHARGE_DISCOUNT("청구할인 결제속성");

    private String description;
}