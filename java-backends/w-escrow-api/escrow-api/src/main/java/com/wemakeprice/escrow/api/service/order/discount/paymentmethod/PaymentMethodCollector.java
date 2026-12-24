package com.wemakeprice.escrow.api.service.order.discount.paymentmethod;

import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import com.wemakeprice.order.product.ShipType;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 결제수단 전용 쿠폰들의 결제수단 추출
 */
@Service
public class PaymentMethodCollector {

    public Set<PaymentMethodDto> getPaymentMethodSet(List<DiscountBundle> discountBundles, List<CouponDiscount> cartDiscounts) {

        if (CollectionUtils.isEmpty(discountBundles) && CollectionUtils.isEmpty(cartDiscounts)) {
            return Collections.emptySet();
        }

        Set<PaymentMethodDto> paymentMethods = new HashSet<>();

        addDiscountBundlePaymentMethods(paymentMethods, discountBundles);
        addDiscountPaymentMethods(paymentMethods, cartDiscounts);

        return paymentMethods;
    }

    private void addDiscountBundlePaymentMethods(Set<PaymentMethodDto> paymentMethods, List<DiscountBundle> discountBundles) {
        if (discountBundles == null) {
            return;
        }

        for (DiscountBundle discountBundle : discountBundles) {
            for (DiscountProduct discountProduct : discountBundle.getDiscountProducts()) {
                addDiscountPaymentMethods(paymentMethods, discountProduct.getCouponProdBasicList());
                addDiscountPaymentMethods(paymentMethods, discountProduct.getCouponProdAddList());
            }

            if (!ShipType.FREE.getCode().equals(discountBundle.getShipType())) {
                addDiscountPaymentMethods(paymentMethods, discountBundle.getCouponShipList());
            }
        }
    }

    private void addDiscountPaymentMethods(Set<PaymentMethodDto> paymentMethods, List<CouponDiscount> couponDiscounts) {
        if (couponDiscounts == null) {
            return;
        }

        for (CouponDiscount couponDiscount : couponDiscounts) {
            if (StringUtils.isNotBlank(couponDiscount.getPaymentMethod())) {
                paymentMethods.add(PaymentMethodDto.create(couponDiscount));
            }
        }
    }
}
