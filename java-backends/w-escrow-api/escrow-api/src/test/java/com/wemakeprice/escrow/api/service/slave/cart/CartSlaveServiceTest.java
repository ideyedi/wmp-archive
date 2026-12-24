package com.wemakeprice.escrow.api.service.slave.cart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import com.wemakeprice.escrow.api.mapper.order.CartSelectMapper;
import com.wemakeprice.escrow.api.mapper.order.CartSlaveMapper;
import com.wemakeprice.escrow.common.dto.cart.CartCount;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CartSlaveServiceTest {

    @InjectMocks
    CartSlaveService cartSlaveService;

    @Mock
    CartSlaveMapper cartSlaveMapper;

    @Mock
    CartSelectMapper cartSelectMapper;

    @Test
    public void getCartCount_member() {
        // given
        long mid = 100L;
        long cartNo = 1;
        int cartQty = 5;
        int martQty = 1;
        String sessionId = null;

        CartCount expectedCount = new CartCount();
        expectedCount.setCartNo(cartNo);
        expectedCount.setCartQty(cartQty);
        expectedCount.setMartQty(martQty);

        given(cartSlaveMapper.selectCartCount(mid, sessionId)).willReturn(expectedCount);

        // when
        CartCount cartCount = cartSlaveService.getCartCount(mid, sessionId);

        // then
        assertThat(cartCount.getCartNo()).isEqualTo(cartNo);
        assertThat(cartCount.getCartQty()).isEqualTo(cartQty);
        assertThat(cartCount.getMartQty()).isEqualTo(martQty);
    }

    @Test
    public void getCartCount_cartCountIsNull_member() {
        // given
        long mid = 100L;
        long cartNo = 1;
        int cartQty = 5;
        int martQty = 1;
        String sessionId = null;

        CartCount expectedCount = new CartCount();
        expectedCount.setCartNo(cartNo);
        expectedCount.setCartQty(cartQty);
        expectedCount.setMartQty(martQty);

        given(cartSlaveMapper.selectCartCount(mid, sessionId)).willReturn(null);
        given(cartSelectMapper.selectCartCount(mid, sessionId)).willReturn(expectedCount);

        // when
        CartCount cartCount = cartSlaveService.getCartCount(mid, sessionId);

        // then
        assertThat(cartCount.getCartNo()).isEqualTo(cartNo);
        assertThat(cartCount.getCartQty()).isEqualTo(cartQty);
        assertThat(cartCount.getMartQty()).isEqualTo(martQty);
    }

    @Test
    public void getCartCount_noMember() {
        // given
        long mid = 0;
        long cartNo = 1;
        int cartQty = 5;
        int martQty = 1;
        String sessionId = "sessionId";

        CartCount expectedCount = new CartCount();
        expectedCount.setCartNo(cartNo);
        expectedCount.setCartQty(cartQty);
        expectedCount.setMartQty(martQty);

        given(cartSlaveMapper.selectCartCount(mid, sessionId)).willReturn(expectedCount);

        // when
        CartCount cartCount = cartSlaveService.getCartCount(mid, sessionId);

        // then
        assertThat(cartCount.getCartNo()).isEqualTo(cartNo);
        assertThat(cartCount.getCartQty()).isEqualTo(cartQty);
        assertThat(cartCount.getMartQty()).isEqualTo(martQty);
    }

    @Test
    public void getCartCount_cartCountIsNull_noMember() {
        // given
        long mid = 0;
        long cartNo = 1;
        int cartQty = 5;
        int martQty = 1;
        String sessionId = "sessionId";

        CartCount expectedCount = new CartCount();
        expectedCount.setCartNo(cartNo);
        expectedCount.setCartQty(cartQty);
        expectedCount.setMartQty(martQty);

        given(cartSlaveMapper.selectCartCount(mid, sessionId)).willReturn(null);
        given(cartSelectMapper.selectCartCount(mid, sessionId)).willReturn(expectedCount);

        // when
        CartCount cartCount = cartSlaveService.getCartCount(mid, sessionId);

        // then
        assertThat(cartCount.getCartNo()).isEqualTo(cartNo);
        assertThat(cartCount.getCartQty()).isEqualTo(cartQty);
        assertThat(cartCount.getMartQty()).isEqualTo(martQty);
    }
}
