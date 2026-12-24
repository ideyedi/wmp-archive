package com.wemakeprice.escrow.api.service.order.discount.coupon;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.benefit.CouponTypePolicy;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import com.wemakeprice.order.discount.DiscountCalculateType;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AvailableProductCouponServiceTest {
    private AvailableProductCouponService service = new AvailableProductCouponService();
    @Test
    public void testCreate() {

        OrderCoupon item = OrderCouponBuilder.anOrderCoupon().salePrice(2000).build();
        CouponOrderGetDto prodCoupon1 = aProdCoupon(1, 100);
        CouponOrderGetDto prodCoupon2 = aProdCoupon(2, 300);
        CouponOrderGetDto prodAddCoupon = aProdAddCoupon(10, 200);
        CouponOrderGetDto notProdAddCoupon = aProdAddCoupon(20, 2100);
        CouponOrderGetDto shipCoupon = aShipCoupon(30, 1000);
        CouponOrderGetDto notPaymentPolicy_shipCoupon = aShipCoupon(30, 1000);
        notPaymentPolicy_shipCoupon.setPaymentMethod("test");

        List<CouponOrderGetDto> coupons = Lists.newArrayList(
                prodCoupon1, prodCoupon2, prodAddCoupon, notProdAddCoupon,
                shipCoupon, notPaymentPolicy_shipCoupon
        );
        OrderCouponPaymentPolicy orderCouponPaymentPolicy = new OrderCouponPaymentPolicy(Lists.newArrayList());

        AvailableProductCoupon availableProductCoupon = service.getAvailable(item, coupons, orderCouponPaymentPolicy);

        assertThat(availableProductCoupon.getCouponProdBasicList().size()).isEqualTo(2);
        assertThat(availableProductCoupon.getCouponProdBasicList().get(0).getCouponNo()).isEqualTo(1);
        assertThat(availableProductCoupon.getCouponProdBasicList().get(1).getCouponNo()).isEqualTo(2);

        assertThat(availableProductCoupon.getCouponProdAddList().size()).isEqualTo(1);
        assertThat(availableProductCoupon.getCouponProdAddList().get(0).getCouponNo()).isEqualTo(10);

        assertThat(availableProductCoupon.getCouponShipList().size()).isEqualTo(1);
        assertThat(availableProductCoupon.getCouponShipList().get(0).getCouponNo()).isEqualTo(30);

    }

    @Test
    public void testCreate_empty() {
        AvailableProductCoupon availableProductCoupon = service.getAvailable(OrderCouponBuilder.anOrderCoupon().build(),
                null, null);

        assertThat(availableProductCoupon.getCouponProdBasicList()).isEmpty();
    }

    private CouponOrderGetDto aProdCoupon(int couponNo, int discountPrice) {
        return aCoupon(couponNo, CouponTypePolicy.PROD, discountPrice, Constants.COUPON_APPLY_TYPE_BASIC);
    }

    private CouponOrderGetDto aProdAddCoupon(int couponNo, int discountPrice) {
        return aCoupon(couponNo, CouponTypePolicy.PROD, discountPrice, Constants.COUPON_APPLY_TYPE_ADD);
    }

    private CouponOrderGetDto aShipCoupon(int couponNo, int discountPrice) {
        return aCoupon(couponNo, CouponTypePolicy.SHIP, discountPrice, null);
    }

    private CouponOrderGetDto aCoupon(int couponNo, CouponTypePolicy couponType, int discountPrice, String applyType) {
        CouponOrderGetDto coupon = new CouponOrderGetDto();
        coupon.setCouponNo(couponNo);
        coupon.setCouponType(couponType.getCode());
        coupon.setDiscountType(DiscountCalculateType.PRICE.getCode());
        coupon.setDiscountPrice(discountPrice);
        coupon.setApplyType(applyType);
        return coupon;
    }


}