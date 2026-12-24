package com.wemakeprice.escrow.api.service.order.discount.auto;

import com.wemakeprice.escrow.common.dto.order.coupon.CouponOrderGetDtoBuilder;
import com.wemakeprice.escrow.common.dto.order.coupon.DiscountOrderGetDtoBuilder;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder;
import org.assertj.core.util.Lists;

import java.util.List;

public class OrderCouponTestCase {

    public static List<OrderCoupon> rateCoupon_1Coupon_2Prods() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(10000)
                        .salePriceQty(5)
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(200)
                        .salePrice(20000)
                        .salePriceQty(1)
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                        ))
                        .build()
        );
    }

    public static List<OrderCoupon> directAndCouponDiscountSamePrice() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(10000)
                        .salePriceQty(1)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(1000).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(500).build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(500).build()
                        ))
                        .build()
        );
    }

    public static List<OrderCoupon> partnerDirectAndCouponDiscountSamePrice() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(10000)
                        .salePriceQty(1)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(1000).provider("PARTNER").build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(1000).build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(1000).build()
                        ))
                        .build()
        );
    }

    public static List<OrderCoupon> partnerDirectAndCouponDiscount_2prod() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(10000)
                        .salePriceQty(1)
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(1000).build()
                        ))
                        .build(),
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(200)
                        .salePrice(10000)
                        .salePriceQty(3)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(6000).provider("PARTNER").build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(1000).build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(1500).build()
                        ))
                        .build()
        );
    }

    public static List<OrderCoupon> directAndCoupon2Prods() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(200).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(22).discountType("RATE").discountRate(5).build()
                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(200)
                        .salePrice(2000)
                        .salePriceQty(2)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(200).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(22).discountType("RATE").discountRate(5).build()
                        ))
                        .build()
        );
    }

    public static List<OrderCoupon> directAnd10Coupons4Prods() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(200).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(1).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(54).issueNo(15).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(54).issueNo(16).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(54).issueNo(17).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(55).issueNo(18).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(56).issueNo(19).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(57).issueNo(20).discountType("RATE").discountRate(5).build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(22).discountType("RATE").discountRate(5).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(23).discountType("RATE").discountRate(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(62).issueNo(24).discountType("RATE").discountRate(1).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(63).issueNo(25).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(64).issueNo(26).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(65).issueNo(27).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(65).issueNo(28).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(65).issueNo(29).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(66).issueNo(30).discountType("RATE").discountRate(5).build()

                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(200)
                        .salePrice(2000)
                        .salePriceQty(5)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(200).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(40).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(41).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(42).discountType("RATE").discountRate(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(43).discountType("RATE").discountRate(1).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(54).issueNo(44).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(54).issueNo(45).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(54).issueNo(46).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(55).issueNo(47).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(56).issueNo(48).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(57).issueNo(49).discountType("RATE").discountRate(5).build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(22).discountType("RATE").discountRate(5).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(23).discountType("RATE").discountRate(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(62).issueNo(24).discountType("RATE").discountRate(1).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(63).issueNo(25).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(64).issueNo(26).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(65).issueNo(27).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(65).issueNo(28).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(60).parentMethodCd("EASY").build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(60).parentMethodCd("EASY").build()
                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(300)
                        .salePrice(5000)
                        .salePriceQty(1)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(300).provider("PARTNER").build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(40).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(41).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(42).discountType("RATE").discountRate(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(43).discountType("RATE").discountRate(1).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(54).issueNo(44).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(54).issueNo(45).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(54).issueNo(46).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(55).issueNo(47).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(56).issueNo(48).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(57).issueNo(49).discountType("RATE").discountRate(5).build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(22).discountType("RATE").discountRate(5).build()//
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(23).discountType("RATE").discountRate(10).build()//
                                , CouponOrderGetDtoBuilder.builder().couponNo(62).issueNo(24).discountType("RATE").discountRate(1).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(63).issueNo(25).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(64).issueNo(26).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(65).issueNo(27).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(65).issueNo(28).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(60).parentMethodCd("EASY").build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(60).parentMethodCd("EASY").build()
                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(400)
                        .salePrice(10000)
                        .salePriceQty(1)
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(70).issueNo(100).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(71).issueNo(101).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(72).issueNo(102).discountType("RATE").discountRate(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(73).issueNo(103).discountType("RATE").discountRate(1).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(74).issueNo(104).discountType("PRICE").discountRate(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(74).issueNo(105).discountType("PRICE").discountRate(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(74).issueNo(106).discountType("PRICE").discountRate(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(75).issueNo(107).discountType("PRICE").discountRate(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(76).issueNo(108).discountType("PRICE").discountRate(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(77).issueNo(109).discountType("RATE").discountRate(5).build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(22).discountType("RATE").discountRate(5).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(23).discountType("RATE").discountRate(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(62).issueNo(24).discountType("RATE").discountRate(1).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(63).issueNo(25).discountType("PRICE").discountRate(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(64).issueNo(26).discountType("PRICE").discountRate(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(65).issueNo(27).discountType("PRICE").discountRate(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(65).issueNo(28).discountType("PRICE").discountRate(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(60).parentMethodCd("EASY").build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(60).parentMethodCd("EASY").build()
                        ))
                        .build()
        );
    }

    public static List<OrderCoupon> hasPaymentCoupon() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(200).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).parentMethodCd("CARD")
                                        .paymentMethod("W170").isApplyApp("Y").isApplyMw("Y").isApplyPc("Y").build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(22).discountType("RATE").discountRate(5).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(23).discountType("RATE").discountRate(50).parentMethodCd("CARD")
                                        .paymentMethod("W170").isApplyApp("Y").isApplyMw("Y").isApplyPc("Y").build()
                        ))
                        .build()
                , OrderCouponBuilder.anOrderCoupon()
                        .prodNo(200)
                        .salePrice(2000)
                        .salePriceQty(2)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(200).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(22).discountType("RATE").discountRate(5).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(60).parentMethodCd("EASY").paymentMethod("W170").build()
                        ))
                        .build()
        );
    }

    public static List<OrderCoupon> hasPaymentCoupon_pc() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(200).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).parentMethodCd("CARD")
                                        .paymentMethod("W170").isApplyApp("N").isApplyMw("N").isApplyPc("Y").build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(21).discountType("PRICE").discountPrice(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(61).issueNo(22).discountType("RATE").discountRate(5).build()
                        ))
                        .build()
        );
    }

    public static List<OrderCoupon> hasPaymentCoupon_wpay() {
        return Lists.newArrayList(
                OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(200).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).parentMethodCd("CARD")
                                        .paymentMethod("W170").isApplyApp("Y").isApplyMw("Y").isApplyPc("N").wpayYn("Y").build()
                        ))
                        .build()
        );
    }
}
