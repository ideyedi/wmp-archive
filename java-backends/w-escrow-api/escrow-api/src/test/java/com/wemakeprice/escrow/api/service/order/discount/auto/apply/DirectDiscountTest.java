package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountProduct;
import com.wemakeprice.escrow.common.dto.order.coupon.CouponOrderGetDtoBuilder;
import com.wemakeprice.escrow.common.dto.order.coupon.DiscountOrderGetDtoBuilder;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class DirectDiscountTest {

    @Test
    public void directDiscountApplyTest_empty() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new DirectDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(1).discountType("PRICE").discountPrice(200).build()
                        ))
                        .build(),
                context);

        assertThat(discountCase.isPresent()).isFalse();
    }

    @Test
    public void directDiscountApplyTest_rate() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new DirectDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("RATE").discountRate(10).discountMax(500).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(1).discountType("PRICE").discountPrice(200).build()
                        ))
                        .build(),
                context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getProdNo()).isEqualTo(100);
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(200);
    }

    @Test
    public void directDiscountApplyTest_rate_maxPrice() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new DirectDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(20000)
                        .salePriceQty(2)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("RATE").discountRate(10).discountMax(500).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(1).discountType("PRICE").discountPrice(200).build()
                        ))
                        .build(),
                context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(1000);
    }

    @Test
    public void directDiscountApplyTest_price() {
        AutoDiscountContext context = new AutoDiscountContext();
        Optional<AutoDiscountProduct> discountCase = new DirectDiscount().apply(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(20000)
                        .salePriceQty(1)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(300).build()))
                        .couponProdBasicList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(50).issueNo(1).discountType("PRICE").discountPrice(200).build()
                        ))
                        .build(),
                context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(300);
    }

}
