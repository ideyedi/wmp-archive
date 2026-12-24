package com.wemakeprice.order.cart.validator;

import com.wemakeprice.order.builder.cart.CartAggregateBuilder;
import org.junit.Test;

import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;
import static org.assertj.core.api.Assertions.assertThat;


public class CartAggregateTest {

    @Test
    public void testGetCartOrPurchaseMsg_장바구니() {
        CartAggregate target = CartAggregateBuilder.aCartAggregate().build();
        assertThat(target.getCartOrPurchaseMsg()).isEqualTo(new String[]{"장바구니에 담을 수"});
    }

    @Test
    public void testGetCartOrPurchaseMsg_바로구매() {
        CartAggregate target = CartAggregateBuilder.aCartAggregate().withRequest(anRequest().directOrder()).build();
        assertThat(target.getCartOrPurchaseMsg()).isEqualTo(new String[]{"구매할 수"});
    }

}