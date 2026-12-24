package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CouponDuplicateFilterTest {

    @Test
    public void testFilterCoupon() {
        OrderCoupon orderCoupon1 = OrderCouponBuilder.anOrderCoupon()
                .couponProdBasicList(Lists.newArrayList(coupon(1), coupon(2)))
                .couponProdAddList(Lists.newArrayList(coupon(3)))
                .couponShipList(null)
                .build();
        OrderCoupon orderCoupon2 = OrderCouponBuilder.anOrderCoupon()
                .couponProdBasicList(Lists.newArrayList(coupon(1), coupon(4)))
                .couponProdAddList(null)
                .couponShipList(Lists.newArrayList(coupon(5), coupon(5)))
                .build();

        List<OrderCoupon> orderProdCouponList = Lists.newArrayList(orderCoupon1, orderCoupon2);

        List<CouponOrderGetDto> result = CouponDuplicateFilter.getFilteredOrderCoupons(orderProdCouponList);

        assertThat(result.size()).isEqualTo(5);

    }

    private CouponOrderGetDto coupon(int couponNo) {
        CouponOrderGetDto coupon = new CouponOrderGetDto();
        coupon.setCouponNo(couponNo);
        return coupon;
    }
}