package com.wemakeprice.escrow.common.dto.payment;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "환불방법")
public class Refund {
    @ApiModelProperty(notes = "환불수단(계좌:ACCOUNT,포인트:POINT)", required = true)
    private String refundType;
    @ApiModelProperty(notes = "환불계좌정보")
    private AccountDto accountDto;
}
