package com.wemakeprice.escrow.common.dto.cart;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.util.CollectionUtils;

@Getter
@Setter
@ToString
@ApiModel("장바구니 저장 By 주문번호")
public class CartSaveByOrderNoRequest {

    @ApiModelProperty(notes = "주문번호", required = true)
    private long orderNo;

    @ApiModelProperty(notes = "옵션", required = true)
    private List<CartSaveByOrderNoOpt> opts;

    @Getter
    @Setter
    @ToString
    public static class CartSaveByOrderNoOpt {
        private long optNo;
        private int qty;
    }

    public boolean isValidation() {
        return this.orderNo < 0L || CollectionUtils.isEmpty(this.opts);
    }

    public Map<Long, Integer> toOptMap() {
        return this.opts.stream()
            .collect(Collectors.toMap(CartSaveByOrderNoOpt::getOptNo, CartSaveByOrderNoOpt::getQty, (e1, e2) -> e1));
    }
}
