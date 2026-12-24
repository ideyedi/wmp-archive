package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountProduct;
import com.wemakeprice.escrow.common.dto.order.coupon.CouponOrderGetDtoBuilder;
import com.wemakeprice.escrow.common.dto.order.coupon.DiscountOrderGetDtoBuilder;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBuilder;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class DiscountApplicationTest {

    @Test
    public void getDiscountsByProdTest_selectDirectDiscount() {
        AutoDiscountContext context = new AutoDiscountContext();
        DiscountApplication discountApplication = new BySalesPrice();
        Optional<AutoDiscountProduct> discountCase = discountApplication.getDiscountsByProd(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(2)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(300).build()))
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
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(600);
    }

    @Test
    public void getDiscountsByProdTest_selectCouponDiscount() {
        AutoDiscountContext context = new AutoDiscountContext();
        DiscountApplication discountApplication = new BySalesPrice();
        Optional<AutoDiscountProduct> discountCase = discountApplication.getDiscountsByProd(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(1)
                        .directProdList(Lists.newArrayList(DiscountOrderGetDtoBuilder.builder().discountNo(10).discountType("PRICE").discountPrice(300).build()))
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
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(350);
    }

    @Test
    public void getDiscountsByProdTest_noDiscount() {
        AutoDiscountContext context = new AutoDiscountContext();
        DiscountApplication discountApplication = new BySalesPrice();
        Optional<AutoDiscountProduct> discountCase = discountApplication.getDiscountsByProd(OrderCouponBuilder.anOrderCoupon()
                        .prodNo(100)
                        .salePrice(1000)
                        .salePriceQty(1)
                        .couponProdAddList(Lists.newArrayList(
                                CouponOrderGetDtoBuilder.builder().couponNo(53).issueNo(14).discountType("RATE").discountRate(60).parentMethodCd("EASY").build()
                        ))
                        .build()
                , context);

        assertThat(discountCase.isPresent()).isTrue();
        assertThat(discountCase.get().getProdNo()).isEqualTo(100);
        assertThat(discountCase.get().getSalePrice()).isEqualTo(1000);
        assertThat(discountCase.get().getTotalDiscountAmt()).isEqualTo(0);
    }
}