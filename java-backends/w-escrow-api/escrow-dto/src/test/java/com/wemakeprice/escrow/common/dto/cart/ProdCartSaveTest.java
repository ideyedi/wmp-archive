package com.wemakeprice.escrow.common.dto.cart;

import org.assertj.core.util.Lists;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class ProdCartSaveTest {

    @Test
    public void testGetQuantity_empty() {
        ProdCartSave prodCartSave = new ProdCartSave();
        assertThat(prodCartSave.getQuantity()).isZero();
    }

    @Test
    public void testGetQuantity() {
        ProdCartSave prodCartSave = new ProdCartSave();
        prodCartSave.setCartOptionSave(Lists.newArrayList());
        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setQty(1);
        prodCartSave.getCartOptionSave().add(cartOptionSave);
        cartOptionSave = new CartOptionSave();
        cartOptionSave.setQty(2);
        prodCartSave.getCartOptionSave().add(cartOptionSave);

        assertThat(prodCartSave.getQuantity()).isEqualTo(3);
    }
}