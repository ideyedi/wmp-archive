package com.wemakeprice.escrow.common.dto.cart;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

@Getter
@Api(description = "재구매")
public class RebuyInfo {

    @ApiModelProperty(notes = "주문번호", required = true)
    private long orderNo;
}
