package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDiscount;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedBundle;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply.DiscountAppliedProduct;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.PaymentMethodDiscountResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.PaymentMethodDiscountedBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.PaymentMethodDiscountedProduct;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.util.CollectionUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PaymentMethodDiscountConverter {

    public static List<PaymentMethodDiscountResponse> fromPaymentMethodDiscount(List<PaymentMethodDiscount> paymentMethodDiscount) {
        if (CollectionUtils.isEmpty(paymentMethodDiscount)) {
            return Collections.emptyList();
        }

        return paymentMethodDiscount.stream()
            .map(r -> PaymentMethodDiscountResponse.builder()
                .parentMethodCd(r.getPaymentMethod().getParentMethodCd())
                .paymentMethod(r.getPaymentMethod().getPaymentMethodCd())
                .paymentMethodNm(r.getPaymentMethod().getPaymentMethodNm())
                .wpayYn(r.getPaymentMethod().getWpayYn())
                .discountedProducts(fromDiscountAppliedProduct(r.getDiscountedProducts()))
                .discountedBundles(fromDiscountAppliedBundle(r.getDiscountedBundles()))
                .couponCart(r.getCouponCart())
                .cartDiscountAmt(r.getCartDiscountAmt())
                .diffDiscountAmt(r.getDiffDiscountAmt())
                .totalDiscountAmt(r.getTotalDiscountAmt())
                .build())
            .collect(Collectors.toList());
    }

    private static List<PaymentMethodDiscountedProduct> fromDiscountAppliedProduct(List<DiscountAppliedProduct> discountedProducts) {
        if (CollectionUtils.isEmpty(discountedProducts)) {
            return Collections.emptyList();
        }

        return discountedProducts.stream()
            .map(p -> PaymentMethodDiscountedProduct.builder()
                .prodNo(p.getProdNo())
                .salePrice(p.getSalePrice())
                .orderQty(p.getOrderQty())
                .discountOptList(p.getDiscountOptList())
                .totalSalePrice(p.getTotalSalePrice())
                .directDiscount(p.getDirectDiscount())
                .prodBasicDiscount(p.getProdBasicDiscount())
                .prodAddDiscount(p.getProdAddDiscount())
                .build())
            .collect(Collectors.toList());
    }

    private static List<PaymentMethodDiscountedBundle> fromDiscountAppliedBundle(List<DiscountAppliedBundle> discountedBundles) {
        if (CollectionUtils.isEmpty(discountedBundles)) {
            return Collections.emptyList();
        }

        return discountedBundles.stream()
            .map(b -> PaymentMethodDiscountedBundle.builder()
                .bundleKey(b.getBundleKey())
                .shippingDiscount(b.getShippingDiscount())
                .totalDiscountAmt(b.getTotalDiscountAmt())
                .build())
            .collect(Collectors.toList());
    }
}
