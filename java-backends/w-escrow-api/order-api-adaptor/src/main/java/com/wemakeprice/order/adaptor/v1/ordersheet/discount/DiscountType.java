package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import org.springframework.util.ObjectUtils;

public enum DiscountType {
    PRICE,  // 정액 할인
    RATE;   // 정률 할인

    public static DiscountType from(String name) {
        if(ObjectUtils.isEmpty(name)) {
            return null;
        } else {
            return DiscountType.valueOf(name);
        }
    }
}
