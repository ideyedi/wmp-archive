package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

import com.wemakeprice.order.adaptor.v1.ordersheet.user.ParentMethodCd;
import java.util.Arrays;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WPayCouponPaymentMethodCd {

    CHAI(ParentMethodCd.CARD, "W950", "CHAI"),
    KAKAO_PAY(ParentMethodCd.CARD, "W955", "KKAO"),
    ZERO_PAY(ParentMethodCd.CARD, "W999", "ZERO"),
    NAVER_PAY(ParentMethodCd.EASY, "NPAY", "NPAY");

    private final ParentMethodCd parentMethodCd;
    private final String paymentMethodCd;
    private final String wpayPaymentMethodCd;

    public String getParentMethodCd() {
        return this.parentMethodCd.getName();
    }

    private static List<WPayCouponPaymentMethodCd> bundleExceptMethodCds() {
        return Arrays.asList(ZERO_PAY);
    }

    public static boolean isBundleExceptEnable(String parentMethodCd, String paymentMethodCd) {
        return bundleExceptMethodCds().stream()
            .noneMatch(couponPaymentMethod -> couponPaymentMethod.getParentMethodCd().equals(parentMethodCd)
                && couponPaymentMethod.getPaymentMethodCd().equals(paymentMethodCd));
    }
}
