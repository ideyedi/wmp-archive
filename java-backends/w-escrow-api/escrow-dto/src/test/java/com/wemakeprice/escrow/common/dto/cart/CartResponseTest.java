package com.wemakeprice.escrow.common.dto.cart;

import org.junit.Test;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

public class CartResponseTest {

    @Test
    public void getBranchId() {
        CartResponse cartResponse = makeCartResponse();
        String branchId = "GS001";
        Cart cart = new Cart();
        cart.setBranchId(branchId);
        addCart(cartResponse, cart);

        cart = new Cart();
        cart.setBranchId(null);
        addCart(cartResponse, cart);

        assertThat(cartResponse.getOrderBranchId()).isEqualTo(branchId);
    }

    @Test
    public void getBranchId_is_null() {
        CartResponse cartResponse = makeCartResponse();
        Cart cart = new Cart();
        cart.setBranchId(null);
        addCart(cartResponse, cart);
        assertThat(cartResponse.getOrderBranchId()).isNull();
    }

    private CartResponse makeCartResponse() {
        ArrayList<CartShipPolicyNo> cartShipPolicyNoList = new ArrayList<>();
        cartShipPolicyNoList.add(new CartShipPolicyNo());

        CartResponse cartResponse = new CartResponse();
        cartResponse.setCartShipPolicyNoList(cartShipPolicyNoList);

        return cartResponse;
    }

    private void addCart(CartResponse cartResponse, Cart cart) {
        if (ObjectUtils.isEmpty(cartResponse.getCartShipPolicyNoList())) {
            return;
        }
        cartResponse.getCartShipPolicyNoList().get(0).getCartList().add(cart);
    }
}