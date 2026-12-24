package com.wemakeprice.escrow.common.dto.claim;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "주문취소결과")
public class ClaimOrderCancelResponse {

    @ApiModelProperty(notes = "처리결과(성공,실패)", required = true)
    private String result;

    public static ClaimOrderCancelResponse success() {
        ClaimOrderCancelResponse claimOrderCancelResponse = new ClaimOrderCancelResponse();
        claimOrderCancelResponse.setResult("성공");
        return claimOrderCancelResponse;
    }
}
