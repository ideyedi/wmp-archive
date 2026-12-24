package com.wemakeprice.order.cart.creator;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CartSaveCreator {

    public static CartSave from(Cart cart) {
        CartSave cartSave = new CartSave();
        cartSave.setMid(cart.getMid());
        cartSave.setSessionId(cart.getSessionId());
        cartSave.setCartNo(cart.getCartNo());
        return cartSave;
    }
}
