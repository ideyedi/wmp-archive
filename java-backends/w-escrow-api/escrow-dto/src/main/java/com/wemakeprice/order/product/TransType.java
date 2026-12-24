package com.wemakeprice.order.product;

import lombok.Getter;

@Getter
public enum TransType {
    CONSIGNMENT("C", "위탁판매"),
    DIRECT("D", "직매입");

    private final String code;
    private final String description;

    TransType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static TransType from(String code) {
        return DIRECT.code.equals(code) ? DIRECT : CONSIGNMENT;
    }
}
