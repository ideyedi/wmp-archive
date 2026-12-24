package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum ProductType {
    NEW("N"), // 새상품
    USED("U"), // 중고
    REFURBISHED("R"), // 리퍼
    RESALE("B"), // 반품(리세일)
    ORDER("O"), // 주문제작
    E_TICKET("E"), // E티켓
    RENTAL("T"), // 렌탈
    LOCAL("L"), // 지역상품
    MART("M"), // 마트
    UNKNOWN("UNKNOWN"); // 알 수 없음

    private final String code;

    ProductType(String code) {
        this.code = code;
    }
}
