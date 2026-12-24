package com.wemakeprice.escrow.api.service.order.discount.auto;


import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountedProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class AutoDiscountApplierTest {

    @Test
    public void discountApply_coupon() {
        DiscountProduct discountProduct = DiscountProduct.builder()
                .couponProdBasicList(Lists.newArrayList(
                        couponDiscount(1),
                        couponDiscount(2),
                        couponDiscount(3)))
                .couponProdAddList(Lists.newArrayList(
                        couponDiscount(21),
                        couponDiscount(22),
                        couponDiscount(23)))
                .build();
        DiscountedProduct autoDiscount = new DiscountedProduct();
        autoDiscount.setProductCoupon(couponDiscount(2));
        autoDiscount.setAddCoupon(couponDiscount(21));

        AutoDiscountApplier autoDiscountApplier = new AutoDiscountApplier(null, null, null);
        autoDiscountApplier.discountApply(discountProduct, autoDiscount);

        Optional<CouponDiscount> applyProdCoupon = discountProduct.getCouponProdBasicList().stream().filter(c -> c.getIssueNo() == 2).findFirst();
        Optional<CouponDiscount> applyAddCoupon = discountProduct.getCouponProdAddList().stream().filter(c -> c.getIssueNo() == 21).findFirst();
        Optional<CouponDiscount> otherCoupon1 = discountProduct.getCouponProdBasicList().stream().filter(c -> c.getIssueNo() == 1).findFirst();
        Optional<CouponDiscount> otherCoupon2 = discountProduct.getCouponProdAddList().stream().filter(c -> c.getIssueNo() == 22).findFirst();
        assertThat(applyProdCoupon.isPresent()).isTrue();
        assertThat(applyProdCoupon.get().isApply()).isTrue();
        assertThat(applyAddCoupon.isPresent()).isTrue();
        assertThat(applyAddCoupon.get().isApply()).isTrue();
        assertThat(otherCoupon1.isPresent()).isTrue();
        assertThat(otherCoupon1.get().isApply()).isFalse();
        assertThat(otherCoupon2.isPresent()).isTrue();
        assertThat(otherCoupon2.get().isApply()).isFalse();
    }

    @Test
    public void discountApply_direct() {
        DiscountProduct discountProduct = DiscountProduct.builder()
                .directProdList(Lists.newArrayList(
                        directDiscount(1),
                        directDiscount(2),
                        directDiscount(3)))
                .build();
        DiscountedProduct autoDiscount = new DiscountedProduct();
        autoDiscount.setDirectDiscount(directDiscount(2));

        AutoDiscountApplier autoDiscountApplier = new AutoDiscountApplier(null, null, null);
        autoDiscountApplier.discountApply(discountProduct, autoDiscount);

        Optional<DirectDiscount> applyDirectDiscount = discountProduct.getDirectProdList().stream().filter(d -> d.getDiscountNo() == 2).findFirst();
        Optional<DirectDiscount> otherDirectDiscount = discountProduct.getDirectProdList().stream().filter(d -> d.getDiscountNo() == 3).findFirst();
        assertThat(applyDirectDiscount.isPresent()).isTrue();
        assertThat(applyDirectDiscount.get().isApply()).isTrue();
        assertThat(otherDirectDiscount.isPresent()).isTrue();
        assertThat(otherDirectDiscount.get().isApply()).isFalse();
    }


    private CouponDiscount couponDiscount(long issueNo) {
        CouponDiscount couponDiscount = CouponDiscount.builder().build();
        couponDiscount.setIssueNo(issueNo);
        return couponDiscount;
    }

    private DirectDiscount directDiscount(int discountNo) {
        DirectDiscount directDiscount = DirectDiscount.builder().build();
        directDiscount.setDiscountNo(discountNo);
        return directDiscount;
    }
}