package com.wemakeprice.escrow.common.dto.cart;

import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "특정기간 주문 구매제한정보")
public class PurchaseLimitDuration extends BaseModel {

    @ApiModelProperty(notes = "주문상품번호", required = true)
    private long orderProdNo;
    @ApiModelProperty(notes = "주문상품수량", required = true)
    private int orderProdQty;
    @ApiModelProperty(notes = "주문수량(주문상품수량-클레임상품수량)", required = true)
    private int prodQty;

}
