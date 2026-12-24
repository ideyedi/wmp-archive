package com.wemakeprice.order.discount.coupon;

import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderCartGetDto;
import com.wemakeprice.order.discount.DiscountCalculateType;
import com.wemakeprice.order.discount.coupon.temp.CouponRequestContext;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class CartCouponServiceTest {
    @InjectMocks
    private CartCouponService cartCouponService;

    @Mock
    private LegacyCouponAdaptor couponAdaptor;

    @Test
    public void testGetCoupon() throws Exception {
        CouponRequestContext couponRequestContext = mock(CouponRequestContext.class);

        CouponOrderCartGetDto available = new CouponOrderCartGetDto();
        available.setProdNoList(Lists.newArrayList(1L, 2L));
        available.setDiscountType(DiscountCalculateType.PRICE.getCode());
        available.setDiscountPrice(100);
        available.setPurchaseMin(0);

        CouponOrderCartGetDto not = new CouponOrderCartGetDto();
        not.setProdNoList(Lists.newArrayList(3L));
        not.setDiscountType(DiscountCalculateType.PRICE.getCode());
        not.setDiscountPrice(100);
        not.setPurchaseMin(901);

        given(couponAdaptor.getAvailableCartCoupons(any(CouponRequestForAvailable.class))).willReturn(Lists.newArrayList(available, not));
        given(couponRequestContext.getTotalSalePrice(available.getProdNoList())).willReturn(900L);
        given(couponRequestContext.getTotalSalePrice(not.getProdNoList())).willReturn(900L);

        List<CouponOrderCartGetDto> result = cartCouponService.getCoupons(couponRequestContext);
        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0)).isEqualTo(available);
    }

    @Test
    public void testGetCoupon_under_purchase_min() throws Exception {
        CouponRequestContext couponRequestContext = mock(CouponRequestContext.class);
        CouponOrderCartGetDto cartCoupon = new CouponOrderCartGetDto();
        cartCoupon.setProdNoList(Lists.newArrayList(3L));
        cartCoupon.setDiscountType(DiscountCalculateType.PRICE.getCode());
        cartCoupon.setDiscountPrice(100);
        cartCoupon.setPurchaseMin(901);

        given(couponAdaptor.getAvailableCartCoupons(any(CouponRequestForAvailable.class))).willReturn(Lists.newArrayList(cartCoupon));
        given(couponRequestContext.getTotalSalePrice(cartCoupon.getProdNoList())).willReturn(900L);

        assertThat(cartCouponService.getCoupons(couponRequestContext)).isEmpty();
    }

    @Test
    public void testGetCoupon_couponDiscountPrice_over_salePrice() throws Exception {
        CouponRequestContext couponRequestContext = mock(CouponRequestContext.class);
        CouponOrderCartGetDto cartCoupon = new CouponOrderCartGetDto();
        cartCoupon.setProdNoList(Lists.newArrayList(1L));
        cartCoupon.setDiscountType(DiscountCalculateType.PRICE.getCode());
        cartCoupon.setDiscountPrice(1000);
        cartCoupon.setPurchaseMin(0);

        given(couponAdaptor.getAvailableCartCoupons(any(CouponRequestForAvailable.class))).willReturn(Lists.newArrayList(cartCoupon));
        given(couponRequestContext.getTotalSalePrice(cartCoupon.getProdNoList())).willReturn(900L);

        assertThat(cartCouponService.getCoupons(couponRequestContext)).isEmpty();
    }


}