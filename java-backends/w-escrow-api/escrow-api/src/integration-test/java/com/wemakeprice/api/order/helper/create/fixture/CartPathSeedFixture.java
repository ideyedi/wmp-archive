package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.cart.CartPathSeed;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;

public class CartPathSeedFixture {
    public static CartPathSeed from(CartResponse orderSheet) {
        CartPathSeed result = new CartPathSeed();
        result.setCartPathNo(orderSheet.getCartPathNo());
        return result;
    }
}
