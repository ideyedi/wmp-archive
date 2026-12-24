package com.wemakeprice.order.product;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Getter
public enum ProductType {

    NEW("N"),           // 새상품
    USED("U"),          // 중고
    REFURBISHED("R"),   // 리퍼
    RESALE("B"),        // 반품(리세일)
    ORDER("O"),         // 주문제작
    E_TICKET("E"),      // E티켓
    RENTAL("T"),        // 렌탈
    LOCAL("L"),         // 지역상품
    MART("M"),          // 마트
    UNKNOWN("UNKNOWN"); // 알 수 없음

    private final String code;

    ProductType(String code) {
        this.code = code;
    }

    private static final Map<String, ProductType> PRODUCT_TYPE_MAP = Arrays.stream(ProductType.values())
            .collect(Collectors.toMap(ProductType::getCode, Function.identity()));

    public static ProductType from(String code) {
        ProductType productType = PRODUCT_TYPE_MAP.get(code);
        if (null == productType) {
            log.warn("code is unknown. code : {}", code);
            return ProductType.UNKNOWN;
        }
        return productType;
    }

    public static boolean isNoneDeliveryProd(String code) {
        return E_TICKET.code.equals(code) || LOCAL.code.equals(code);
    }
}
