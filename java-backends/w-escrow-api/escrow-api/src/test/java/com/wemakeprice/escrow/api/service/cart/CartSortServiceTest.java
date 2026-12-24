package com.wemakeprice.escrow.api.service.cart;

import static org.assertj.core.api.Assertions.assertThat;

import com.wemakeprice.escrow.api.mapper.order.CartMapper;
import com.wemakeprice.escrow.api.service.order.discount.CartDiscountFinder;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.order.cart.builder.CartBuilder;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CartSortServiceTest {

    @Mock
    private CartMapper cartMapper;
    @Mock
    private PrdService prdService;
    @Mock
    private CartDiscountFinder cartDiscountFinder;
    @InjectMocks
    private CartSortService cartSortService;

    @Test
    public void testGroupingByProductOptions() {
        List<Cart> cartList = new ArrayList<>();
        cartList.add(new CartBuilder().branchId("GS001").cartType(Cart.CartType.MART)
                .productNo(100).optNo(1111).build());
        cartList.add(new CartBuilder().branchId("GS002").cartType(Cart.CartType.MART)
                .productNo(100).optNo(2222).build());
        cartList.add(new CartBuilder().branchId("GS001").cartType(Cart.CartType.MART)
                .productNo(100).optNo(2222).build());
        cartList.add(new CartBuilder().branchId("GS003").cartType(Cart.CartType.MART)
                .productNo(100).optNo(1111).build());

        List<Cart> result = cartSortService.groupingByProductOptions(cartList);

        assertThat(result.size()).isEqualTo(1);
    }
}
