package com.wemakeprice.api.coupon.helper;

import com.wemakeprice.escrow.common.dto.payment.Platform;
import com.wemakeprice.green.web.client.header.UserAgentType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CouponRequest {
    @Builder.Default
    private long mid = 1000000599; // user@example.com

    private Long affiliateCd;

    @Builder.Default
    private UserAgentType userAgentType = UserAgentType.PC;

    @Builder.Default
    private String platform = Platform.PC.name();

    private CouponBuilder prodCoupon;

    private CouponBuilder shipCoupon;

    private CouponBuilder discount;

    private CouponBuilder cartCoupon;

    private CouponBuilder cardDiscount;
}
