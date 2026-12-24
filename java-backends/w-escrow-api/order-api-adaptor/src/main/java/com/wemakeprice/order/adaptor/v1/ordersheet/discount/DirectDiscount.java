package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class DirectDiscount extends Discount {
    private int discountNo;
    private String discountKind;
    private String provider;

    @Builder
    public DirectDiscount(String name, DiscountType discountType, long salePriceDiscount, int discountPrice, int discountRate, int discountMax, int purchaseMin, String parentMethodCd, String paymentMethod, String paymentMethodNm) {
        super(name, discountType, salePriceDiscount, discountPrice, discountRate, discountMax, purchaseMin, parentMethodCd, paymentMethod, paymentMethodNm, false);
    }
}
