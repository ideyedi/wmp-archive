package com.wemakeprice.escrow.common.dto.cart;

import com.wemakeprice.order.product.SaleStatus;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CartTest {

    @Test
    public void test_textOption_CartOption() {
        Cart cart = new Cart();

        List<CartOption> cartOptions = Lists.newArrayList();

        CartOption saleCartOption = aCartOption("title");
        cartOptions.add(saleCartOption);

        cartOptions.add(aCartOption("test"));
        cartOptions.add(aCartOption("12344"));
        cart.setCartOption(cartOptions);
        cart.setOptYn("Y");

        assertThat(cart.getTotalAmount()).isEqualTo(saleCartOption.getQty() * saleCartOption.getOptSalePrice());
    }

    private CartOption aCartOption(String title1) {
        CartOption cartOption = new CartOption();

        cartOption.setQty(10);
        cartOption.setOptSalePrice(1000);
        cartOption.setOptPrice(100);
        cartOption.setSaleStatus(SaleStatus.SALE.getCode());
        cartOption.setTopt1Title(title1);
        cartOption.setTopt2Title("");
        cartOption.setProdTopt1Title("title");

        return cartOption;
    }
}