package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@ApiModel("장바구니-삭제")
public class CartDelete extends BaseModel implements Serializable{

    @JsonProperty(required = true)
    @ApiModelProperty(value = "장바구니번호", required = true, position = 1)
    private long cartNo;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "회원일련번호", required = true, position = 2)
    private long mid;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "세션아이디", required = true, position = 3)
    private String sessionId;
    @JsonProperty(required = false)
    @ApiModelProperty(value = "상품번호", required = false, position = 4)
    private long prodNo;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "장바구니순번(String 배열) ", required = true, position = 5)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<Long> cartSeq;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @ApiModelProperty(value = "상품번호 리스트", position = 6)
    private List<Long> prodNoList;
    @ApiModelProperty(value = "지점ID")
    private String branchId;

    public static CartDelete create(long cartNo, long prodNo, long mid) {
        CartDelete cartDelete = new CartDelete();
        cartDelete.setCartNo(cartNo);
        cartDelete.setProdNo(prodNo);
        cartDelete.setMid(mid);
        return cartDelete;
    }
}
