package com.wemakeprice.order.product;

import lombok.Getter;

@Getter
public enum ShipAreaType {
    WHOLE("WHOLE", "전국"),
    NO_MOUNTAIN_ISLAND("NO_MOUNTAIN_ISLAND", "전국(제주, 도서산간 제외)");

    private String code;
    private String text;

    ShipAreaType(final String code, final String text) {
        this.code = code;
        this.text = text;
    }

    public boolean isEquals(String shipAreaCode) {
        return this.code.equals(shipAreaCode);
    }
}
