package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/**
 * http://internal.example.com/pages/viewpage.action?pageId=149402785
 */
@Getter
@Setter
@NoArgsConstructor
public class WPayPaymentMethodPolicy {
    private String noEventPaymentMethod;
    private String eventPaymentMethod;
    private String noCardCouponPaymentDetailMethod;
    private String cardCouponPaymentDetailMethod;

    public static WPayPaymentMethodPolicy of(String noEventPaymentMethod, String eventPaymentMethod, String noCardCouponPaymentDetailMethod, String cardCouponPaymentDetailMethod) {
        WPayPaymentMethodPolicy policy = new WPayPaymentMethodPolicy();
        policy.setNoEventPaymentMethod(noEventPaymentMethod);
        policy.setEventPaymentMethod(eventPaymentMethod);
        policy.setNoCardCouponPaymentDetailMethod(noCardCouponPaymentDetailMethod);
        policy.setCardCouponPaymentDetailMethod(cardCouponPaymentDetailMethod);
        return policy;
    }
}

