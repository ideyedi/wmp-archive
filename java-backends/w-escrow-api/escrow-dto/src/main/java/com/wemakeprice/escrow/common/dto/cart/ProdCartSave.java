package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.ImmutableList;
import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.order.OrderableItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel("장바구니-딜(상품상세)-저장")
public class ProdCartSave extends BaseModel implements Serializable, OrderableItem {

    @JsonProperty(required = true)
    @ApiModelProperty(value = "상품번호", required = true, position = 6)
    private long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(value = "상품가격", required = true, position = 7)
    private long salePrice;

    @ApiModelProperty(value = "장바구니제한여부(Y:제한설정,N:제한없음)", position = 8)
    private String cartLimitYn = "N";

    @JsonProperty(required = true)
    @ApiModelProperty(value = "장바구니옵션정보", required = true, position = 9)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<CartOptionSave> cartOptionSave;

    @ApiModelProperty(hidden = true)
    @Override
    public long getProductNo() {
        return prodNo;
    }

    @ApiModelProperty(hidden = true)
    @Override
    public int getQuantity() {
        return Optional.ofNullable(cartOptionSave)
                .orElse(ImmutableList.of()).stream().mapToInt(CartOptionSave::getQty).sum();
    }

    @Override
    public long getSalePrice() {
        return salePrice;
    }

    public static ProdCartSave create(long prodNo, List<CartOptionSave> cartOptionSave) {
        ProdCartSave prodCartSave = new ProdCartSave();
        prodCartSave.setProdNo(prodNo);
        prodCartSave.setCartOptionSave(cartOptionSave);
        return prodCartSave;
    }
}
