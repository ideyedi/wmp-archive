package com.wemakeprice.escrow.common.dto.point;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 6. 23..
 */
@Data
public class PointBalance {
    @JsonProperty(required = true)
    @ApiModelProperty(value = "유저 아이디")
    private String userId;

    @JsonProperty(required = true)
    @ApiModelProperty(value = "무료 포인트")
    private String freePrice;

    @JsonProperty(required = true)
    @ApiModelProperty(value = "유료 포인트")
    private String cashPrice;

    @JsonProperty(required = true)
    @ApiModelProperty(value = "합산 포인트")
    private String totalPrice;

    @JsonProperty(required = true)
    @ApiModelProperty(value = "api 결과")
    private String result;

    private String expectFreeExpirePrice;

    private String expectCashExpirePrice;

    private String expectTotalExpirePrice;
}