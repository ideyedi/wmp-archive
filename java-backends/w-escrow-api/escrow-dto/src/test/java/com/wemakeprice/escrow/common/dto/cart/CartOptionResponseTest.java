package com.wemakeprice.escrow.common.dto.cart;

import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CartOptionResponseTest {

    @Test
    public void notMart() {

        CartOptionResponse cartOptionResponse = new CartOptionResponse();
        List<Cart> cartList = Lists.newArrayList();
        Cart cart = new Cart();
        cart.setBranchId("");
        cartList.add(cart);

        cart = new Cart();
        cart.setBranchId(null);
        cartList.add(cart);

        cartOptionResponse.setCartList(cartList);

        assertThat(cartOptionResponse.isMart()).isFalse();
    }

    @Test
    public void isMart() {

        CartOptionResponse cartOptionResponse = new CartOptionResponse();
        List<Cart> cartList = Lists.newArrayList();
        Cart cart = new Cart();
        cart.setBranchId("GS001");
        cartList.add(cart);
        cartOptionResponse.setCartList(cartList);

        assertThat(cartOptionResponse.isMart()).isTrue();
    }
}
