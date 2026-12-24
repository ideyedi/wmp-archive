package com.wemakeprice.escrow.common.dto.cart;

import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@ApiModel("장바구니 수량 결과")
@EqualsAndHashCode(callSuper=false)
public class CartCount extends BaseModel implements Serializable {

    private static final long serialVersionUID = -5071712580586108220L;

    @ApiModelProperty(value = "장바구니 번호")
    private Long cartNo = 0L;
    @ApiModelProperty(value = "장바구니 전체수량")
    private int cartQty;
    @ApiModelProperty(value = "장바구니 당일배송 상품 수량")
    private int martQty;
    @ApiModelProperty(value = "장바구니 WStyle 상품 수량")
    private int wstyleQty;
}