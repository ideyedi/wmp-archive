package com.wemakeprice.escrow.common.model;

import lombok.Getter;

@Getter
public enum ResultMessageType {

    SUCCESS("0000"),
    FAIL("9999")
    ;

    private final String code;

    ResultMessageType(String code) {
        this.code = code;
    }
}
