package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

public enum DirectDiscountType {

    PRODUCT("PROD")
    , AFFILIATE("AFFI")
    ;

    @Getter
    private final String code;

    DirectDiscountType(String code) {
        this.code = code;
    }

    public static List<String> codes() {
        return Arrays.stream(DirectDiscountType.values())
            .map(DirectDiscountType::getCode)
            .collect(Collectors.toList());
    }
}
