package com.wemakeprice.escrow.support.dto;

import lombok.Getter;

public enum BooleanType implements CodeEnum {
    Y("Y"), N("N");

    @Getter
    private String code;

    BooleanType(String code) {
        this.code = code;
    }
}
