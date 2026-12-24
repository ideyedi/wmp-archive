package com.wemakeprice.api.coupon.helper;

import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponDiscountCheck;
import org.assertj.core.util.Lists;

public class CouponFixture {
    private CouponFixture() {
    }

    /**
     * 상품쿠폰 기본할인
     *
     * @return
     */
    public static CouponBuilder baseProdCoupon() {
        OrderCouponDiscountCheck coupon = new OrderCouponDiscountCheck();
        coupon.setCouponNo(3876);
        coupon.setIssueNo(5333094);
        coupon.setProdNoList(Lists.newArrayList(100111391L));

        return CouponBuilder.builder().withCoupons(coupon);
    }

    /**
     * 상품쿠폰 추가할인
     *
     * @return
     */
    public static CouponBuilder addProdCoupon() {
        OrderCouponDiscountCheck coupon = new OrderCouponDiscountCheck();
        coupon.setCouponNo(3877);
        coupon.setIssueNo(5333098);
        coupon.setProdNoList(Lists.newArrayList(100111391L));

        return CouponBuilder.builder().withCoupons(coupon);
    }

    /**
     * 배송비쿠폰
     *
     * @return
     */
    public static CouponBuilder shipCoupon() {
        OrderCouponDiscountCheck coupon = new OrderCouponDiscountCheck();
        coupon.setCouponNo(3841);
        coupon.setIssueNo(5333117);
        coupon.setProdNoList(Lists.newArrayList(100111391L));

        return CouponBuilder.builder().withCoupons(coupon);
    }

    /**
     * 상품 즉시할인
     *
     * @return
     */
    public static CouponBuilder discountProdCoupon() {
        OrderCouponDiscountCheck coupon = new OrderCouponDiscountCheck();
        coupon.setDiscountNo(3955);
        coupon.setLcateCd(1000018);
        coupon.setMcateCd(2000055);
        coupon.setScateCd(3000300);
        coupon.setDcateCd(4001766);
        coupon.setProdNoList(Lists.newArrayList(100111391L));

        return CouponBuilder.builder().withCoupons(coupon);
    }

    /**
     * 배송비 즉시할인
     *
     * @return
     */
    public static CouponBuilder discountShipCoupon() {
        OrderCouponDiscountCheck coupon = new OrderCouponDiscountCheck();
        coupon.setCouponNo(3957);
        coupon.setIssueNo(5333094);
        coupon.setProdNoList(Lists.newArrayList(100111391L));

        return CouponBuilder.builder().withCoupons(coupon);
    }

    /**
     * 제휴 할인
     *
     * @return
     */
    public static CouponBuilder affiliateCoupon() {
        OrderCouponDiscountCheck coupon = new OrderCouponDiscountCheck();
        coupon.setDiscountNo(3958);
        coupon.setLcateCd(1000018);
        coupon.setMcateCd(2000055);
        coupon.setScateCd(3000300);
        coupon.setDcateCd(4001766);
        coupon.setProdNoList(Lists.newArrayList(100111391L));

        return CouponBuilder.builder().withCoupons(coupon);
    }

    /**
     * 카드 즉시할인
     *
     * @return
     */
    public static CouponBuilder discountCardCoupon() {
        OrderCouponDiscountCheck coupon = new OrderCouponDiscountCheck();
        coupon.setCouponNo(3959);
        coupon.setIssueNo(5333094);
        coupon.setProdNoList(Lists.newArrayList(100111391L));

        return CouponBuilder.builder().withCoupons(coupon);
    }

    /**
     * 장바구니쿠폰
     *
     * @return
     */
    public static CouponBuilder cartCoupon() {
        OrderCouponDiscountCheck coupon = new OrderCouponDiscountCheck();
        coupon.setCouponNo(3878);
        coupon.setIssueNo(5333094);
        coupon.setProdNoList(Lists.newArrayList(100111391L));

        return CouponBuilder.builder().withCoupons(coupon);
    }

}
