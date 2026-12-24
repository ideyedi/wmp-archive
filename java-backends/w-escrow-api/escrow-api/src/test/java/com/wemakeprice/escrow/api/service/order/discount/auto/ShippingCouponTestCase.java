package com.wemakeprice.escrow.api.service.order.discount.auto;

import com.wemakeprice.escrow.common.dto.order.coupon.CouponOrderGetDtoBuilder;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder;
import org.assertj.core.util.Lists;

import java.util.List;

public class ShippingCouponTestCase {

    public static List<OrderCoupon> discountType() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .shipFee(2500)
                        .salePriceQty(2)
                        .couponShipList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(1000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).build()
                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(200)
                        .salePrice(2000)
                        .shipFee(3000)
                        .salePriceQty(1)
                        .couponShipList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(1000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).build()
                        ))
                        .build()

        );
    }

    public static List<OrderCoupon> paymentCoupon() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .shipFee(2500)
                        .salePriceQty(2)
                        .couponShipList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).parentMethodCd("CARD")
                                        .paymentMethod("W170").isApplyApp("Y").isApplyMw("Y").isApplyPc("N").wpayYn("Y").build()
                        ))
                        .build()
        );
    }

    public static List<OrderCoupon> bundle() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .bundle()
                        .shipFee(3000)
                        .couponShipList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(1000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).build()
                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(200)
                        .salePrice(2000)
                        .salePriceQty(1)
                        .bundle()
                        .shipFee(3000)
                        .couponShipList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(1000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).build()
                        ))
                        .build()

        );
    }

    public static List<OrderCoupon> bundle2() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .bundle()
                        .shipFee(2000)
                        .couponShipList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(1000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).build()
                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(200)
                        .salePrice(2000)
                        .salePriceQty(1)
                        .bundle()
                        .shipPolicyNo("800")
                        .shipFee(3000)
                        .couponShipList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(1000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).build()
                        ))
                        .build()

        );
    }

    public static List<OrderCoupon> composite() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .shipFee(2500)
                        .bundle()
                        .couponShipList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(1000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).build()
                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(200)
                        .shipFee(2500)
                        .bundle()
                        .couponShipList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(1000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).build()
                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(300)
                        .shipFee(3000)
                        .shipPolicyNo("800")
                        .couponShipList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(500).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(63).issueNo(24).discountType("RATE").discountRate(50).build()
                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(400)
                        .shipFee(3000)
                        .shipPolicyNo("800")
                        .couponShipList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(500).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(63).issueNo(24).discountType("RATE").discountRate(50).build()
                        ))
                        .build()

        );
    }
}
