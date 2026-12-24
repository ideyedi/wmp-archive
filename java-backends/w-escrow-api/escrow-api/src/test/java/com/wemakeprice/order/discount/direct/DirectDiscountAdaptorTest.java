package com.wemakeprice.order.discount.direct;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderCardGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitRequest;
import com.wemakeprice.escrow.support.discount.RemoteCardDiscount;
import com.wemakeprice.escrow.support.discount.RemoteDiscount;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class DirectDiscountAdaptorTest {
    @InjectMocks
    private DirectDiscountAdaptor adaptor;

    @Mock
    private CouponAdaptor couponAdaptor;

    @Mock
    private BenefitRequestFactory benefitRequestFactory;

    @Test
    public void testGetAvailableDiscount() throws Exception {
        BenefitForOrderSetDto dto = new BenefitForOrderSetDto();
        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList());
        DirectDiscountRequestForAvailable request = DirectDiscountRequestForAvailable.create(dto, orderCouponPaymentPolicy);

        RemoteCardDiscount remoteCardDiscount = new RemoteCardDiscount();
        RemoteDiscount available = new RemoteDiscount();
        RemoteDiscount not = new RemoteDiscount();
        not.setPaymentMethod("W010");
        remoteCardDiscount.setCardDiscounts(Lists.newArrayList(available, not));
        RemoteBenefitRequest remoteBenefitRequest = new RemoteBenefitRequest();

        given(benefitRequestFactory.create(request.getDto())).willReturn(remoteBenefitRequest);
        given(couponAdaptor.getCardDiscount(remoteBenefitRequest)).willReturn(remoteCardDiscount);

        List<DiscountOrderCardGetDto> result = adaptor.getAvailableCardDiscount(request);
        assertThat(result.size()).isEqualTo(1);
    }
}