package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import lombok.Getter;
import org.springframework.util.StringUtils;

public enum ApplyType {

    BASIC("BASIC")
    , ADD("ADD")
    ;

    @Getter
    private final String code;

    ApplyType(String code) {
        this.code = code;
    }

    public static ApplyType from(String name) {
        return StringUtils.isEmpty(name) ? null : ApplyType.valueOf(name);
    }
}
