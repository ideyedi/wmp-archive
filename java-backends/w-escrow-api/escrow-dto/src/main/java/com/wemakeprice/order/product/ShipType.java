package com.wemakeprice.order.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
@Slf4j
@RequiredArgsConstructor
public enum ShipType {
    COND("COND", "조건부"),
    FIXED("FIXED", "유료"),
    FREE("FREE", "무료");

    private final String code;
    private final String text;

    private static final Map<String, ShipType> SHIP_TYPE_MAP = Arrays.stream(ShipType.values())
            .collect(Collectors.toMap(ShipType::getCode, Function.identity()));

    public static ShipType from(String code) {
        try {
            return SHIP_TYPE_MAP.get(code);
        } catch (Exception e) {
            log.error("배송비 타입 Enum Code 오류. {}", code);
            return null;
        }
    }
}
