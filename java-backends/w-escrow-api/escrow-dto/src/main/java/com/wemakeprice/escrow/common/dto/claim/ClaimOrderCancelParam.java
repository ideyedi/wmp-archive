package com.wemakeprice.escrow.common.dto.claim;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "주문취소요청")
public class ClaimOrderCancelParam {

    @ApiModelProperty(notes = "구매번호", required = true, position = 1)
    private long purchaseNo;
    @ApiModelProperty(notes = "묶음번호", required = true, position = 2)
    private long bundleNo;
    @ApiModelProperty(notes = "상품번호", required = true, position = 3)
    private long prodNo;
    @ApiModelProperty(notes = "옵션번호", required = true, position = 4)
    private long optNo;
    @ApiModelProperty(notes = "취소수량", required = true, position = 5)
    private int cancelQty;
    @ApiModelProperty(notes = "클레임번들번호", required = true, position = 6)
    private long claimBundleNo;
    @ApiModelProperty(notes = "회원일련번호", required = true, position = 7)
    private long mid;
    @ApiModelProperty(notes = "주문옵션번호", required = true, position = 8)
    private long orderOptNo;

    private String prodType;
}
