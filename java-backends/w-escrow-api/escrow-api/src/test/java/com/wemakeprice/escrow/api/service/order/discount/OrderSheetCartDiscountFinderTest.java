package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.api.service.order.discount.direct.ProductDirectDiscountService;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.SearchType;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder.anOrderCoupon;
import static com.wemakeprice.order.cart.builder.CartBuilder.aCart;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class OrderSheetCartDiscountFinderTest {
    @InjectMocks
    private CartDiscountFinder finder;

    @Mock
    private CartDiscountRequestFactory requestFactory;

    @Mock
    private ProductDirectDiscountService productDirectDiscountService;

    @Test
    public void testGet() {
        CartRequest cartRequest = aCartRequest(1, SearchType.CART, null);
        List<Cart> cartList = Lists.newArrayList(aCart().build());

        CartDiscountRequest request = mock(CartDiscountRequest.class);
        List<OrderCoupon> expectedResult = Lists.newArrayList(anOrderCoupon().build());
        given(request.getItems()).willReturn(expectedResult);
        given(requestFactory.create(cartList, 1, null)).willReturn(request);

        List<OrderCoupon> result = finder.getDirectDiscount(cartRequest, cartList);

        assertThat(result).isEqualTo(expectedResult);

        verify(productDirectDiscountService).injectCoupons(request);
    }

    @Test
    public void testGet_empty_cart() {
        CartRequest cartRequest = aCartRequest(1, SearchType.CART, null);

        List<OrderCoupon> result = finder.getDirectDiscount(cartRequest, Collections.emptyList());

        assertThat(result).isEmpty();

        verify(requestFactory, never()).create(anyList(), anyLong(), anyLong());
    }

    @Test
    public void testGet_none_user() {
        CartRequest cartRequest = aCartRequest(0, SearchType.CART, null);

        List<OrderCoupon> result = finder.getDirectDiscount(cartRequest, Lists.newArrayList(aCart().build()));

        assertThat(result).isEmpty();

        verify(requestFactory, never()).create(anyList(), anyLong(), anyLong());
    }

    @Test
    public void testGet_search_type_chatbot() {
        CartRequest cartRequest = aCartRequest(10, SearchType.CHATBOT, null);

        List<OrderCoupon> result = finder.getDirectDiscount(cartRequest, Lists.newArrayList(aCart().build()));

        assertThat(result).isEmpty();

        verify(requestFactory, never()).create(anyList(), anyLong(), anyLong());
    }

    private CartRequest aCartRequest(long mid, SearchType searchType, Long affiliateCd) {
        CartRequest request = new CartRequest();
        request.setMid(mid);
        request.setSearchType(searchType);
        request.setAffiliateCd(affiliateCd);
        return request;
    }
}