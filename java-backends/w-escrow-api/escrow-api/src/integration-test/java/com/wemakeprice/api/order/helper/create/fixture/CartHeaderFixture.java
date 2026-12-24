package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.green.web.client.header.CartHeader;

public class CartHeaderFixture {
    public static CartHeader from(CartResponse orderSheet) {
        CartHeader result = new CartHeader();
        result.setCartNo(orderSheet.getCartNo());
        result.setSessionId(orderSheet.getSessionId());
        return result;
    }
}
