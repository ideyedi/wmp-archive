package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonProperty;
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
@Api(description = "장바구니-(번호,sessionId,갯수) 조회")
public class CartProdCount extends BaseModel {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "장바구니번호", required = true)
    private long cartNo;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "세션아이디", required = true)
    private String sessionId;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품갯수", required = true)
    private long cartQty;


}
