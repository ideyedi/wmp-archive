package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public enum CouponTypePolicy {

    PROD("PROD","상품쿠폰")
    , SHIP("SHIP","배송비쿠폰")
    , CART("CART","장바구니쿠폰")
    ;

    private final String code;
    private final String name;

    CouponTypePolicy(String code, String name) {
        this.code = code;
        this.name = name;
    }

    private static final Map<String, CouponTypePolicy> COUPON_TYPE_POLICY_MAP = Arrays.stream(CouponTypePolicy.values())
            .collect(Collectors.toMap(CouponTypePolicy::getCode, Function.identity()));

    public static CouponTypePolicy from(String code) {
        return COUPON_TYPE_POLICY_MAP.get(code);
    }
}
