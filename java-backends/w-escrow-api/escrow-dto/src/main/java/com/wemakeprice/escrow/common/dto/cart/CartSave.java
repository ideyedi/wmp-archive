package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.cart.Cart.CartType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.util.ObjectUtils;

import java.io.Serializable;
import java.util.List;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper=false)
@ApiModel("장바구니-저장")
public class CartSave extends BaseModel implements Serializable{

    @JsonProperty(required = true)
    @ApiModelProperty(value = "장바구니통로번호", required = true, position = 1)
    private long cartPathNo;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "장바구니번호", required = true, position = 1)
    private long cartNo;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "회원일련번호", required = true, position = 3)
    private long mid;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "세션아이디", required = true, position = 4)
    private String sessionId;
    @JsonProperty(required = false)
    @ApiModelProperty(value = "딜번호", position = 6)
    private long dealNo;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "상품번호", required = true, position = 7)
    private long prodNo;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "상품가격", required = true, position = 8)
    private long salePrice;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "선택여부(Y/N)", required = true, position = 9)
    private String selectionYn;
    @JsonProperty(required = true)
    @ApiModelProperty(value = "상품상세 장바구니저장여부(Y/N)", position = 10)
    private String prodDetailSaveYn;
    public String getProdDetailSaveYn() {
        return prodDetailSaveYn == null ? "N" : prodDetailSaveYn;
    }
    @ApiModelProperty(value = "옵션수정 저장여부(Y/N)", position = 11)
    private String optionSaveYn;
    @ApiModelProperty(value = "장바구니제한여부(Y:제한설정,N:제한없음)", position = 12)
    private String cartLimitYn = "N";
    @JsonProperty(required = true)
    @ApiModelProperty(value = "장바구니옵션정보", required = true, position = 13)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<CartOptionSave> cartOptionSave;
    public List<CartOptionSave> getCartOptionSave() {
        return cartOptionSave == null ? Lists.newArrayList() : cartOptionSave;
    }
    @ApiModelProperty(value = "카트구분")
    private Cart.CartType cartType;
    public Cart.CartType getCartType() {
        if (cartType == null) {
            return ObjectUtils.isEmpty(branchId) ? Cart.CartType.NORMAL : Cart.CartType.MART;
        } else {
            return cartType;
        }
    }
    @ApiModelProperty(value = "지점ID")
    private String branchId;

    public static CartSave create(long cartNo, String sessionId, long mid, String selectionYn, long dealNo) {
        CartSave cartSave = new CartSave();
        cartSave.setCartNo(cartNo);
        cartSave.setSessionId(sessionId);
        cartSave.setMid(mid);
        cartSave.setSelectionYn(selectionYn);
        cartSave.setDealNo(dealNo);
        return cartSave;
    }

    @Builder
    private CartSave(long cartPathNo, long cartNo, long mid, String sessionId, long dealNo, long prodNo, long salePrice,
        String selectionYn, String prodDetailSaveYn, String optionSaveYn, String cartLimitYn,
        List<CartOptionSave> cartOptionSave, CartType cartType, String branchId) {
        this.cartPathNo = cartPathNo;
        this.cartNo = cartNo;
        this.mid = mid;
        this.sessionId = sessionId;
        this.dealNo = dealNo;
        this.prodNo = prodNo;
        this.salePrice = salePrice;
        this.selectionYn = selectionYn;
        this.prodDetailSaveYn = prodDetailSaveYn;
        this.optionSaveYn = optionSaveYn;
        this.cartLimitYn = cartLimitYn;
        this.cartOptionSave = cartOptionSave;
        this.cartType = cartType;
        this.branchId = branchId;
    }
}
