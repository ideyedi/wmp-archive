package com.wemakeprice.order.cart.creator;

import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CartPathSeedCreator {

    public static CartPathSeed from(CartSave cartSave) {
        CartPathSeed cartPathSeed = new CartPathSeed();
        cartPathSeed.setCartNo(cartSave.getCartNo());
        cartPathSeed.setMid(cartSave.getMid());
        cartPathSeed.setSessionId(cartSave.getSessionId());
        return cartPathSeed;
    }
}
