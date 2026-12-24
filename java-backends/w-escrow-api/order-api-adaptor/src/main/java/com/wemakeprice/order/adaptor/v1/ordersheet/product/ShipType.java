package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Getter
@Slf4j
@RequiredArgsConstructor
public enum ShipType {
    COND("COND", "조건부"),
    FIXED("FIXED", "유료"),
    FREE("FREE", "무료");

    private final String code;
    private final String text;
}
