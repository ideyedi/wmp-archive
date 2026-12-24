package com.wemakeprice.escrow.common.dto.claim;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "주문취소상태 조회")
public class ClaimOrderCancelStatus {

    @ApiModelProperty(notes = "결제번호", required = true)
    private long paymentNo;
    @ApiModelProperty(notes = "구매번호", required = true)
    private long purchaseNo;
    @ApiModelProperty(notes = "결제상태(F2,F3)만 주문취소 가능", required = true)
    private String paymentStatus;
    @ApiModelProperty(notes = "배송번호", required = true)
    private long shipNo;
    @ApiModelProperty(notes = "배송상태(NN,D1,D2)만 주문취소 가능", required = true)
    private String shipStatus;

}
