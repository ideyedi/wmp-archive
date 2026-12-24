package com.wemakeprice.order.cart.bundle;

import com.wemakeprice.escrow.api.mapper.order.CartSelectMapper;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartShipPolicyNo;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.mart.adaptor.RemoteMartType;
import com.wemakeprice.mart.adaptor.internal.v1.MartAdaptor;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static com.wemakeprice.order.cart.builder.CartBuilder.aCart;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CartShipPolicyNoServiceTest {
    @InjectMocks
    private CartShipPolicyNoService service;

    @Mock
    private CartSelectMapper cartSelectMapper;

    @Mock
    private CartBundleService cartBundleService;

    @Mock
    private MartAdaptor martAdaptor;

    private User user = new User();

    @Test
    public void testGetCartShipPolicy() throws Exception {
        Cart cart = new Cart();
        CartRequest cartRequest = new CartRequest();
        cartRequest.setCart(cart);

        ArrayList<Cart> cartList = Lists.newArrayList(aCart().build());
        given(cartSelectMapper.selectCartList(cart)).willReturn(cartList);

        List<CartShipPolicyNo> expected = Lists.newArrayList(new CartShipPolicyNo());
        given(cartBundleService.toBundle(cartRequest, cartList, user)).willReturn(bundleResult(expected));

        List<CartShipPolicyNo> result = service.getCartShipPolicyNos(cartRequest, user);
        assertThat(result).isEqualTo(expected);
    }

    @Test
    public void testGetCartShipPolicy_carts_empty() throws Exception {
        Cart cart = new Cart();
        CartRequest cartRequest = new CartRequest();
        cartRequest.setCart(cart);

        given(cartSelectMapper.selectCartList(cart)).willReturn(new ArrayList<>());

        List<CartShipPolicyNo> result = service.getCartShipPolicyNos(cartRequest, user);
        assertThat(result).isEmpty();

        verify(cartBundleService, never()).toBundle(any(), any(), any());
    }

    @Test
    public void testGetCartShipPolicy_mart() throws Exception {
        CartRequest cartRequest = new CartRequest();
        cartRequest.setCart(new Cart());
        cartRequest.setCartType(Cart.CartType.MART);

        Cart cart1 = aCart().cartNo(1).branchId("2").build();
        Cart cart2 = aCart().cartNo(2).branchId("1").build();
        Cart cart3 = aCart().cartNo(3).branchId("2").build();
        Cart cart4 = aCart().cartNo(4).branchId("1").build();

        given(cartSelectMapper.selectCartList(cartRequest.getCart())).willReturn(
                Lists.newArrayList(cart1, cart2, cart3, cart4));

        given(cartBundleService.toBundle(cartRequest, Lists.newArrayList(cart1, cart3), user)).willReturn(
                bundleResult(Lists.newArrayList(aPolicyNo("1"))));
        given(cartBundleService.toBundle(cartRequest, Lists.newArrayList(cart2, cart4), user)).willReturn(
                bundleResult(Lists.newArrayList(aPolicyNo("2"))));
        //then
        List<CartShipPolicyNo> result = service.getCartShipPolicyNos(cartRequest, user);

        //verify
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.get(0).getShipPolicyNo()).isEqualTo("1");
        assertThat(result.get(1).getShipPolicyNo()).isEqualTo("2");
        verify(martAdaptor).getBranchByIds(RemoteMartType.GS_FRESH, Lists.newArrayList("2", "1"));
    }

    private BundleResult bundleResult(List<CartShipPolicyNo> cartShipPolicyNos) {
        BundleResult bundleResult = new BundleResult();
        bundleResult.setBundles(cartShipPolicyNos);
        return bundleResult;
    }

    private CartShipPolicyNo aPolicyNo(String policyNo) {
        CartShipPolicyNo result = new CartShipPolicyNo();
        result.setShipPolicyNo(policyNo);
        return result;
    }
}