package com.wemakeprice.api.order.helper.cart;

import com.wemakeprice.api.order.helper.ordersheet.OrderSheetRequest;
import com.wemakeprice.escrow.api.service.cart.CartSaveService;
import com.wemakeprice.escrow.common.dto.cart.CartSaveResponse;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.green.web.client.header.CartHeader;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class TestCartHelper {
    @Autowired
    private CartSaveService cartSaveService;

    public TestCartResponse directBuy(OrderSheetRequest orderSheetRequest) throws Exception {
        DealCartSave request = orderSheetRequest.getCartRequest();

        CartHeader cartHeader = getCartHeader(orderSheetRequest);
        request.setCartNo(cartHeader.getCartNo());
        request.setSessionId(cartHeader.getSessionId());

        CartSaveResponse cartSaveResponse = cartSaveService.saveProdCart(request, orderSheetRequest.getUserAgentType().name());
        assertThat(cartSaveResponse.getCartPathNo()).isNotZero();

        return new TestCartResponse(cartSaveResponse.getCartHeader(), cartSaveResponse.getCartPathNo(), orderSheetRequest.getMid());
    }

    private CartHeader getCartHeader(OrderSheetRequest orderSheetRequest) throws Exception {
        CartHeader cartHeader = new CartHeader();
        cartHeader.setCartNo(0L);
        cartHeader.setSessionId("non_user_session");
        if (orderSheetRequest.getMid() > 0) {
            cartHeader = cartSaveService.createCartSeed(orderSheetRequest.getMid(), true);
        }
        return cartHeader;
    }
}
