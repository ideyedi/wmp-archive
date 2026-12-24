package com.wemakeprice.order.discount.coupon;

import com.google.common.collect.Maps;
import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderCartGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteApplyType;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitRequest;
import com.wemakeprice.escrow.support.coupon.RemoteCoupon;
import com.wemakeprice.escrow.support.coupon.RemoteCouponType;
import com.wemakeprice.escrow.support.coupon.RemoteDiscountCalculateType;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class LegacyCouponAdaptorTest {
    @InjectMocks
    private LegacyCouponAdaptor legacyCouponAdaptor;

    @Mock
    private CouponAdaptor couponAdaptor;

    @Mock
    private BenefitRequestFactory benefitRequestFactory;

    @Test
    public void testGetAvailable_cart_coupons() {
        BenefitForOrderSetDto benefitForOrderSetDto = new BenefitForOrderSetDto();
        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList("W010"));
        CouponRequestForAvailable request = new CouponRequestForAvailable(benefitForOrderSetDto, orderCouponPaymentPolicy);

        RemoteCoupon coupon1 = aRemoteCoupon("W123");
        RemoteCoupon coupon2 = aRemoteCoupon("W010");

        RemoteBenefitRequest benefitRequest = new RemoteBenefitRequest();
        benefitForOrderSetDto.setBenefitForOrderByProdSetDtoList(Arrays.asList(new BenefitForOrderByProdSetDto()));
        Map<String, RemoteCoupon> map = Maps.newHashMap();
        map.put("1", coupon1);
        map.put("2", coupon2);

        given(benefitRequestFactory.create(benefitForOrderSetDto)).willReturn(benefitRequest);
        given(couponAdaptor.getCartCoupons(benefitRequest)).willReturn(map);

        List<CouponOrderCartGetDto> result = legacyCouponAdaptor.getAvailableCartCoupons(request);
        assertThat(result).containsOnly(CouponDtoConverter.toCouponOrderCartGetDto(coupon2));
    }

    private RemoteCoupon aRemoteCoupon(String methodCd) {
        RemoteCoupon remoteCoupon = new RemoteCoupon();
        remoteCoupon.setCouponType(RemoteCouponType.PRODUCT);
        remoteCoupon.setApplyType(RemoteApplyType.BASIC);
        remoteCoupon.setDiscountType(RemoteDiscountCalculateType.PRICE);
        remoteCoupon.setPaymentMethod(methodCd);
        return remoteCoupon;
    }
}
