package com.wemakeprice.escrow.common.dto.order.coupon;

import java.util.Arrays;
import lombok.Getter;

@Getter
public enum CouponValidUserBuyDateType {

    NORMAL("0000"),
    NPU_ONLY("6602"),      // NPU 구매이력이 있는경우
    NPU_6_MONTH("6603"),    // NPU 재가입후 6개월 경과하지 않은경우
    RPU_NONE("6604"), // RPU 구매이력이 없는경우
    RPU_NONE_PERIOD("6605") // RPU 비구매 기간동안 구매이력이 있는경우
    ;

    private final String code;

    CouponValidUserBuyDateType(String code) {
        this.code = code;
    }

    public static CouponValidUserBuyDateType from(String code) {
        return Arrays.stream(values())
            .filter(value -> value.code.equals(code))
            .findFirst()
            .orElse(null);
    }
}
