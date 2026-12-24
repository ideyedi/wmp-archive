package com.wemakeprice.escrow.common.dto.payment.verification;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "주문생성상품정보")
public class TotalOrderProd {

    @ApiModelProperty(notes = "상품번호", required = true)
    private long prodNo;
    @ApiModelProperty(notes = "상품금액", required = true)
    private long prodPrice;
    @ApiModelProperty(notes = "구매수량", required = true)
    private int prodQty;
    private long orderPrice;
}
