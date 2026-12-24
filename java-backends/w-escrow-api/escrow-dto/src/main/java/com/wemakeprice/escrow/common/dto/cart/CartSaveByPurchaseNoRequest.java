package com.wemakeprice.escrow.common.dto.cart;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@ApiModel("장바구니 저장 By 구매번호")
public class CartSaveByPurchaseNoRequest {

    @ApiModelProperty(notes = "구매번호", required = true)
    private long purchaseNo;

    public boolean isValidation() {
        return this.purchaseNo < 0L;
    }
}
