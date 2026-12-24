package com.wemakeprice.escrow.support.coupon;

import com.wemakeprice.escrow.support.dto.CodeEnum;
import lombok.Getter;

public enum RemoteDiscountCalculateType implements CodeEnum {
    PRICE("PRICE"), RATE("RATE");

    @Getter
    private final String code;

    RemoteDiscountCalculateType(String code) {
        this.code = code;
    }
}
