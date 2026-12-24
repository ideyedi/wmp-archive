package com.wemakeprice.order.cart.bundle;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import org.assertj.core.util.Lists;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class BundleResultTest {

    @Test
    public void testGetTotalItemCount() {
        BundleResult bundleResult = new BundleResult();
        CartShipPolicyNo cartShipPolicyNo1 = new CartShipPolicyNo();
        cartShipPolicyNo1.setCartList(Lists.newArrayList(new Cart(), new Cart()));
        CartShipPolicyNo cartShipPolicyNo2 = new CartShipPolicyNo();
        cartShipPolicyNo2.setCartList(Lists.newArrayList(new Cart()));
        bundleResult.setBundles(Lists.newArrayList(cartShipPolicyNo1, cartShipPolicyNo2, new CartShipPolicyNo()));

        assertThat(bundleResult.getTotalItemCount()).isEqualTo(3);
    }
}