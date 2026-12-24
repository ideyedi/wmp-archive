package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.ObjectUtils;

@Getter
@Setter
@AllArgsConstructor
public class Discount {
    private String name;
    private DiscountType discountType;
    private long salePriceDiscount;
    private long discountPrice;
    private int discountRate;
    private int discountMax;
    private int purchaseMin;
    private String parentMethodCd;
    private String paymentMethod;
    private String paymentMethodNm;
    private boolean apply;     // 적용여부

    public boolean fixedPaymentMethod() {
        return !ObjectUtils.isEmpty(parentMethodCd) && !ObjectUtils.isEmpty(paymentMethod);
    }
}
