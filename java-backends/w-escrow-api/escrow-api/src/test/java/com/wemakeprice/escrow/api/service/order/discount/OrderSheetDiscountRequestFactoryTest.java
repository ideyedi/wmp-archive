package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.api.mapper.order.CartPathSelectMapper;
import com.wemakeprice.escrow.common.dto.cart.CartCouponPath;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponParam;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class OrderSheetDiscountRequestFactoryTest {
    @InjectMocks
    private OrderSheetDiscountRequestFactory requestFactory;

    @Mock
    private CartPathSelectMapper cartPathSelectMapper;

    @Mock
    private OrderCouponPaymentPolicyService orderCouponPaymentPolicyService;

    @Test
    public void testCreate() {
        OrderCouponParam param = new OrderCouponParam();
        param.setCartPathNo(1L);
        param.setMid(100);
        param.setSessionId("sessionID");

        CartCouponPath cartCouponPath = new CartCouponPath();
        List<CartCouponPath> cartCouponPathList = Lists.newArrayList(cartCouponPath);
        given(cartPathSelectMapper.selectCartCouponList(param.getCartPathNo(), param.getMid())).willReturn(cartCouponPathList);

        OrderCouponPaymentPolicy paymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList());
        given(orderCouponPaymentPolicyService.get(param, cartCouponPathList)).willReturn(paymentPolicy);

        OrderSheetDiscountRequest request = requestFactory.create(param);

        assertThat(request.getItems().size()).isEqualTo(1);
        assertThat(request.getOrderCouponPaymentPolicy()).isEqualTo(paymentPolicy);
    }

    @Test
    public void testCreate_empty_cartPath() {
        OrderCouponParam param = new OrderCouponParam();
        param.setCartPathNo(1L);
        param.setMid(100);
        param.setSessionId("sessionID");

        given(cartPathSelectMapper.selectCartCouponList(param.getCartPathNo(), param.getMid())).willReturn(Collections.emptyList());

        OrderSheetDiscountRequest request = requestFactory.create(param);

        assertThat(request.getItems()).isEmpty();
        assertThat(request.getOrderCouponPaymentPolicy()).isNull();
    }
}