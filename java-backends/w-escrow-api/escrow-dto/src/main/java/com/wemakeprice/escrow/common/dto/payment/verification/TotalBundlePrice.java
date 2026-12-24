package com.wemakeprice.escrow.common.dto.payment.verification;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "주문생성번들검증")
public class TotalBundlePrice {
    @ApiModelProperty(notes = "배송정책번호", required = true)
    private String shipPolicyNo;
    @ApiModelProperty(notes = "번들별 총배송비쿠폰할인가격", required = true)
    private long totalShipCouponPrice;

}
