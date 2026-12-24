package com.wemakeprice.escrow.common.dto.cart;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.green.web.client.header.CartHeader;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@ApiModel("장바구니-저장결과")
public class CartSaveResponse extends BaseModel implements Serializable{

    @ApiModelProperty(value = "장바구니정보", required = true, position = 1)
    private CartHeader cartHeader;
    @ApiModelProperty(value = "정상저장여부 1이상 성공저장", required = true, position = 2)
    private int cartSaveCount;
    @ApiModelProperty(value = "주문서이동 Key값(구매하기시만 사용)", required = true, position = 3)
    private long cartPathNo;

}
