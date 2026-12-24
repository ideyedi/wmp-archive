package com.wemakeprice.order.cart.creator;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CartOptionSaveCreator {

    public static List<CartOptionSave> from(List<OrderOpt> orderOpts) {
        return orderOpts.stream()
            .map(CartOptionSaveCreator::from)
            .collect(Collectors.toList());
    }

    public static CartOptionSave from(Cart cart) {
        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(cart.getOptNo());
        cartOptionSave.setTopt1Title(cart.getTopt1Title());
        cartOptionSave.setTopt2Title(cart.getTopt2Title());
        cartOptionSave.setTopt1Val(cart.getTopt1Val());
        cartOptionSave.setTopt2Val(cart.getTopt2Val());
        cartOptionSave.setQty(cart.getQty());
        return cartOptionSave;
    }

    private static CartOptionSave from(OrderOpt orderOpt) {
        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(orderOpt.getOptNo());
        cartOptionSave.setTopt1Title(orderOpt.getTopt1Title());
        cartOptionSave.setTopt2Title(orderOpt.getTopt2Title());
        cartOptionSave.setTopt1Val(orderOpt.getTopt1Val());
        cartOptionSave.setTopt2Val(orderOpt.getTopt2Val());
        cartOptionSave.setQty(orderOpt.getOptQty());
        return cartOptionSave;
    }
}
