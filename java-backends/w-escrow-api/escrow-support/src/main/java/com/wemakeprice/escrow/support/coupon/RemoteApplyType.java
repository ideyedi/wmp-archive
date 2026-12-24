package com.wemakeprice.escrow.support.coupon;

import com.wemakeprice.escrow.support.dto.CodeEnum;
import lombok.Getter;

public enum RemoteApplyType implements CodeEnum {
    BASIC("BASIC"), ADD("ADD");

    @Getter
    private final String code;

    RemoteApplyType(String code) {
        this.code = code;
    }

}
