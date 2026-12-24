package com.wemakeprice.order.product;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum SaleStatus {

    SALE("A"),  // 상품 : 판매중
    STOP("S"),  // 상품 : 품절/판매중지_
    CLOSE("F"), // 상품 : 판매종료
    WAIT("P");  // 상품 : 판매대기

    private final String code;

    SaleStatus(String code) {
        this.code = code;
    }

    private static final Map<String, SaleStatus> SALE_STATUS_MAP = Arrays.stream(SaleStatus.values())
            .collect(Collectors.toMap(SaleStatus::getCode, Function.identity()));

    public static SaleStatus from(String code) {
        return SALE_STATUS_MAP.get(code);
    }
}
