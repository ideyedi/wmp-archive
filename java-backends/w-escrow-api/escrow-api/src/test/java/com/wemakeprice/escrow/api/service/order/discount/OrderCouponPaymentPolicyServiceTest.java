package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.api.service.order.OrderPolicyService;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;
import com.wemakeprice.escrow.common.dto.cart.CartCouponPath;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponParam;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class OrderCouponPaymentPolicyServiceTest {

    @InjectMocks
    private OrderCouponPaymentPolicyService orderCouponPaymentPolicyService;

    @Mock
    private OrderPolicyService orderPolicyService;

    @Test
    public void testGet() {
        long affiliateCd = 10;
        OrderCouponParam param = new OrderCouponParam();
        param.setAffiliateCd(affiliateCd);

        CartCouponPath cartCouponPath = new CartCouponPath();
        cartCouponPath.setProdNo(20);
        cartCouponPath.setLcateCd(1);
        cartCouponPath.setMcateCd(2);
        cartCouponPath.setScateCd(3);
        cartCouponPath.setDcateCd(4);

        PaymentPolicyApplyMethod applyMethod = new PaymentPolicyApplyMethod();
        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setParentMethodCd("CARD");
        paymentMethod.setMethodCd("A");
        applyMethod.setPaymentMethod(Lists.newArrayList(paymentMethod));

        ArgumentCaptor<PaymentPolicyMethodResponse> argumentCaptor = ArgumentCaptor.forClass(PaymentPolicyMethodResponse.class);
        given(orderPolicyService.selectPaymentPolicyApplyMethodList(argumentCaptor.capture())).willReturn(applyMethod);

        OrderCouponPaymentPolicy result = orderCouponPaymentPolicyService.get(param, Lists.newArrayList(cartCouponPath));

        assertThat(result.getMethodCd()).containsExactly("A");

        PaymentPolicyMethodResponse captorValue = argumentCaptor.getValue();
        assertThat(captorValue.getPlatform()).isEqualTo("모바일");
        assertThat(captorValue.getChannelId()).isEqualTo(affiliateCd);
        assertThat(captorValue.getProdNoList()).containsExactly(20L);
        assertThat(captorValue.getLcateList()).containsExactly(1);
        assertThat(captorValue.getMcateList()).containsExactly(2);
        assertThat(captorValue.getScateList()).containsExactly(3);
        assertThat(captorValue.getDcateList()).containsExactly(4);
    }

}