package com.wemakeprice.escrow.api.service.order.discount.auto;

import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import com.wemakeprice.green.web.client.header.UserAgentType;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class FixedPaymentCouponFinderTest {

    @InjectMocks
    private FixedPaymentCouponFinder fixedPaymentCouponFinder;

    @Test
    public void getPaymentMethodCd_isEmpty() {
        OrderCouponBundle orderCouponBundle = OrderCouponBundle.create(OrderCouponTestCase.directAndCoupon2Prods());
        List<String> paymentMethod = fixedPaymentCouponFinder.findFixedPaymentMethodCd(orderCouponBundle.getItems(), UserAgentType.APP);
        assertThat(paymentMethod.isEmpty()).isTrue();
    }

    @Test
    public void getPaymentMethodCd_isEmpty_wpay_pc() {
        OrderCouponBundle orderCouponBundle = OrderCouponBundle.create(OrderCouponTestCase.hasPaymentCoupon_wpay());
        List<String> paymentMethod = fixedPaymentCouponFinder.findFixedPaymentMethodCd(orderCouponBundle.getItems(), UserAgentType.PC);
        assertThat(paymentMethod.isEmpty()).isTrue();
    }

    public void getPaymentMethodCd() {
        OrderCouponBundle orderCouponBundle = OrderCouponBundle.create(OrderCouponTestCase.hasPaymentCoupon());
        List<String> paymentMethod = fixedPaymentCouponFinder.findFixedPaymentMethodCd(orderCouponBundle.getItems(), UserAgentType.APP);
        assertThat(paymentMethod.isEmpty()).isFalse();
        assertThat(paymentMethod.get(0)).isEqualTo("W170");
    }

    @Test
    public void getPaymentMethodCd_anotherUserAgent() {
        OrderCouponBundle orderCouponBundle = OrderCouponBundle.create(OrderCouponTestCase.hasPaymentCoupon_pc());
        List<String> paymentMethod = fixedPaymentCouponFinder.findFixedPaymentMethodCd(orderCouponBundle.getItems(), UserAgentType.APP);
        assertThat(paymentMethod.isEmpty()).isTrue();
    }
}