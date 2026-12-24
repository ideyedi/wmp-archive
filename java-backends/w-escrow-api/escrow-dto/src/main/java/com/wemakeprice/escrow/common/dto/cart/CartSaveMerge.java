package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.BaseModel;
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
@ApiModel("장바구니-장바구니Merge")
public class CartSaveMerge extends BaseModel implements Serializable{

    @JsonProperty(required = true)
    @ApiModelProperty(value = "회원일련번호", required = true, position = 1)
    private long mid;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "세션아이디", required = true, position = 2)
    private String sessionId;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "구매하기로그인(Y),그이외호출(N)", required = true, position = 3)
    private String selectionYn;

}
