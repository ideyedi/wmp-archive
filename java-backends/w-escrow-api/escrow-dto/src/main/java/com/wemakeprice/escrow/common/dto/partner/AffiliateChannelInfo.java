package com.wemakeprice.escrow.common.dto.partner;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "제휴채널정보")
public class AffiliateChannelInfo {
    @ApiModelProperty(value = "직접방문쿠폰적용여부", required = true)
    private String directVisitCouponYn;
    @ApiModelProperty(value = "파트너수수료여부")
    private String epCommissionYn;
}