package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
public class PaymentMethodDiscountResponse {

    private final String parentMethodCd;
    private final String paymentMethod;
    private final String paymentMethodNm;
    private final String wpayYn;

    private final List<PaymentMethodDiscountedProduct> discountedProducts;
    private final List<PaymentMethodDiscountedBundle> discountedBundles;
    private final CouponDiscount couponCart;

    private final long cartDiscountAmt;
    private final long diffDiscountAmt;
    private final long totalDiscountAmt;

    @Builder
    private PaymentMethodDiscountResponse(String parentMethodCd, String paymentMethod, String paymentMethodNm, String wpayYn
            , List<PaymentMethodDiscountedProduct> discountedProducts, List<PaymentMethodDiscountedBundle> discountedBundles
            , CouponDiscount couponCart, long cartDiscountAmt, long diffDiscountAmt, long totalDiscountAmt) {

        this.parentMethodCd = parentMethodCd;
        this.paymentMethod = paymentMethod;
        this.paymentMethodNm = paymentMethodNm;
        this.wpayYn = wpayYn;
        this.discountedProducts = discountedProducts;
        this.discountedBundles = discountedBundles;
        this.couponCart = couponCart;
        this.cartDiscountAmt = cartDiscountAmt;
        this.diffDiscountAmt = diffDiscountAmt;
        this.totalDiscountAmt = totalDiscountAmt;
    }
}
