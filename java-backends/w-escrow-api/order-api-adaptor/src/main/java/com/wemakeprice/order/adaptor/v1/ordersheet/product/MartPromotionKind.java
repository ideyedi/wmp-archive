package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import org.apache.commons.lang3.EnumUtils;

import java.util.Optional;

public enum MartPromotionKind {
    ONEMORE,    // 1+1
    OTHER;      // 정의 된 것 외

    public static MartPromotionKind findByName(String name) {
        return Optional.ofNullable(EnumUtils.getEnum(MartPromotionKind.class, name)).orElse(OTHER);
    }
}
