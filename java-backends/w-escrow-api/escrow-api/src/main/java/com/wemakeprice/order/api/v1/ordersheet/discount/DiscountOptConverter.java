package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountOpt;

import java.util.List;
import java.util.stream.Collectors;

public class DiscountOptConverter {
    private DiscountOptConverter() {
    }

    public static List<DiscountOpt> fromDiscountOptOrder(List<CartOption> cartOptions) {
        return cartOptions.stream()
                .map(o -> DiscountOpt.create(o.getOptNo(), o.getQty(), o.getOptSalePrice()))
                .collect(Collectors.toList());
    }
}
