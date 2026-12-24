package com.wemakeprice.escrow.support.coupon;

import com.wemakeprice.escrow.support.dto.CodeEnum;
import lombok.Getter;

public enum RemoteCouponType implements CodeEnum {
    PRODUCT("PROD"),
    SHIP("SHIP"), CART("CART");

    @Getter
    private final String code;

    RemoteCouponType(String code) {
        this.code = code;
    }
}
