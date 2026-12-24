package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountProduct;
import com.wemakeprice.escrow.common.dto.order.coupon.CouponOrderGetDtoBuilder;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class CouponDiscountTest {

    @Test
    public void couponApplyTest_prodCoupon() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new CouponDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(10000)
                        .salePriceQty(2)
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                        ))
                        .build()
                , context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(2000);
    }

    @Test
    public void couponApplyTest_prodCoupon_minusCase1() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new CouponDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(10000)
                        .salePriceQty(1)
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(6000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(11000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                        ))
                        .build()
                , context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(6000);
    }

    @Test
    public void couponApplyTest_prodCoupon_minusCase2() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new CouponDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(10000)
                        .salePriceQty(1)
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(6000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(7000).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                        ))
                        .build()
                , context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(8000);
    }

    @Test
    public void couponApplyTest_hasCardCoupon() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new CouponDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(10000)
                        .salePriceQty(2)
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(300).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(50).parentMethodCd("CARD").build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(60).parentMethodCd("EASY").build()
                        ))
                        .build()
                , context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(2000);
    }

    @Test
    public void couponApplyTest_addCoupon() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new CouponDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(100).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(200).build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(52).issueNo(13).discountType("RATE").discountRate(10).build()
                        ))
                        .build()
                , context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(200);
    }

    @Test
    public void couponApplyTest() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new CouponDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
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
                , context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(400);
    }

    @Test
    public void couponApplyTest_vaildTime() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new CouponDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200)
                                        .validEndDt("2020-06-12 17:00:00").build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(12).discountType("PRICE").discountPrice(200)
                                        .validEndDt("2020-06-12 15:00:00").build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(13).discountType("PRICE").discountPrice(200)
                                        .validEndDt("2020-06-12 14:00:00").build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(14).discountType("PRICE").discountPrice(200)
                                        .validEndDt("2020-06-13 10:00:00").build()
                        ))
                        .build()
                , context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getProductCoupon().getIssueNo()).isEqualTo(12);
        assertThat(discountCase.get().getAddCoupon().getIssueNo()).isEqualTo(13);
    }

    @Test
    public void couponApplyTest_couponNoPriority() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new CouponDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(11).discountType("PRICE").discountPrice(200)
                                        .validEndDt("2020-06-12 17:00:00").build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(51).issueNo(12).discountType("PRICE").discountPrice(200)
                                        .validEndDt("2020-06-12 17:00:00").build()
                        ))
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(60).issueNo(13).discountType("PRICE").discountPrice(200)
                                        .validEndDt("2020-06-12 17:00:00").build()
                                , CouponOrderGetDtoBuilder.builder().couponNo(70).issueNo(14).discountType("PRICE").discountPrice(200)
                                        .validEndDt("2020-06-12 17:00:00").build()
                        ))
                        .build()
                , context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getProductCoupon().getIssueNo()).isEqualTo(11);
        assertThat(discountCase.get().getAddCoupon().getIssueNo()).isEqualTo(13);
    }
}
