package com.wemakeprice.escrow.common.dto.payment;

public enum SubFixedPayMethod {
    POINT("POINT", "네이버페이 포인트"),
    CARD("CARD", "네이버페이 카드");
    private String code;
    private String name;

    SubFixedPayMethod(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }
}