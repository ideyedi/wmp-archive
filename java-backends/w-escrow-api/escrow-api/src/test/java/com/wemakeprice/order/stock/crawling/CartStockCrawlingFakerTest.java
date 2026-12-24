package com.wemakeprice.order.stock.crawling;

import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.order.cart.builder.CartBuilder;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class CartStockCrawlingFakerTest {
      private final CartStockCrawlingFaker crawlingFaker =
              new CartStockCrawlingFaker(new StockFakeDecider(), new StockFakeGenerator());

    @Test
    public void testFakeProductStockIfCrawling() {
        //given
        boolean isMember = false;
        List<CartShipPolicyNo> cartShipPolicyNos = aCartShipPolicyNoListWithStockCount(200, 10, 123, 2,  99999);

        //when
        crawlingFaker.fakeProductStockIfCrawling(isMember, cartShipPolicyNos);

        //then
        List<Integer> fakedStockCount = cartShipPolicyNos.stream()
                .flatMap(cartShipPolicyNo -> cartShipPolicyNo.getCartList().stream())
                .flatMap(cart -> cart.getCartOption().stream())
                .map(CartOption::getStockCount)
                .collect(Collectors.toList());

        assertThat(fakedStockCount.get(1)).isEqualTo(10);
        assertThat(fakedStockCount.get(2)).isEqualTo(123);
        assertThat(fakedStockCount.get(3)).isEqualTo(2);

        assertThat(fakedStockCount.get(0)).isBetween(100, 199);
        assertThat(fakedStockCount.get(4)).isBetween(100, 199);
    }

    @Test
    public void testPassWhenMember() {
        //given
        boolean isMember = true;
        List<CartShipPolicyNo> cartShipPolicyNos = aCartShipPolicyNoListWithStockCount(200, 10, 123, 2,  99999);

        //when
        crawlingFaker.fakeProductStockIfCrawling(isMember, cartShipPolicyNos);

        //then
        List<Integer> fakedStockCount = cartShipPolicyNos.stream()
                .flatMap(cartShipPolicyNo -> cartShipPolicyNo.getCartList().stream())
                .flatMap(cart -> cart.getCartOption().stream())
                .map(CartOption::getStockCount)
                .collect(Collectors.toList());

        assertThat(fakedStockCount.get(0)).isEqualTo(200);
        assertThat(fakedStockCount.get(1)).isEqualTo(10);
        assertThat(fakedStockCount.get(2)).isEqualTo(123);
        assertThat(fakedStockCount.get(3)).isEqualTo(2);
        assertThat(fakedStockCount.get(4)).isEqualTo(99999);
    }

    @Test
    public void testPassWhenEmpty() {
        //given
        boolean isMember = true;
        List<CartShipPolicyNo> cartShipPolicyNos = Collections.emptyList();

        //when
        crawlingFaker.fakeProductStockIfCrawling(isMember, cartShipPolicyNos);

        //then
        assertThat(cartShipPolicyNos).isEmpty();
    }

    private List<CartShipPolicyNo> aCartShipPolicyNoListWithStockCount(int... stockCounts) {
        List<CartShipPolicyNo> result = Lists.newArrayList();
        for (int stockCount : stockCounts) {
            result.add(aCartShipPolicyNo(CartBuilder.aCart().stockCount(stockCount)));
        }
        return result;
    }

    private CartShipPolicyNo aCartShipPolicyNo(CartBuilder... carts) {
        CartShipPolicyNo cartShipPolicyNo = new CartShipPolicyNo();
        cartShipPolicyNo.setCartList(
                Arrays.stream(carts)
                        .map(CartBuilder::build)
                        .collect(Collectors.toList())
        );
        return cartShipPolicyNo;
    }
}