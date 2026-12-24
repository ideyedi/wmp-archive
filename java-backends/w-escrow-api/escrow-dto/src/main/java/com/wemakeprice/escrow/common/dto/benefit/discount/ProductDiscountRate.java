package com.wemakeprice.escrow.common.dto.benefit.discount;

import lombok.Getter;

@Getter
public class ProductDiscountRate {
    private long prodNo;
    private int discountRate;

    public static ProductDiscountRate of(long prodNo, int discountRate) {
        ProductDiscountRate result = new ProductDiscountRate();
        result.prodNo = prodNo;
        result.discountRate = discountRate;
        return result;
    }
}
