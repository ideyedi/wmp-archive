package com.wemakeprice.escrow.api.service.order.realtime.gsshop;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GSShopStockStatus {

    SUCCESS("01", "판매가능"),
    SOLD_OUT("02", "품절"),
    STOCK_SHORTAGE("03", "주문수량 부족"),
    PRICE_DIFFERENT("04", "판매가 불일치");

    private final String code;
    private final String desc;

    public static boolean isSuccess(String code) {
        return SUCCESS.getCode().equals(code);
    }

    public static boolean isStockIssue(String code) {
        return SOLD_OUT.getCode().equals(code) || STOCK_SHORTAGE.getCode().equals(code);
    }

    public static boolean isPriceIssue(String code) {
        return PRICE_DIFFERENT.getCode().equals(code);
    }
}
