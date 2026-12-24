package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
public class OrderSheetDiscountBundlesFilter {

    public List<DiscountBundle> filter(List<DiscountBundle> discountBundles, Predicate<CouponDiscount> filter) {
        if (filter == null) {
            return discountBundles;
        }

        for (DiscountBundle discountBundle : discountBundles) {
            // Filtering Product Discount
            for (DiscountProduct discountProduct : discountBundle.getDiscountProducts()) {
                discountProduct.setCouponProdBasicList(filteredCouponDiscount(discountProduct.getCouponProdBasicList(), filter));
                discountProduct.setCouponProdAddList(filteredCouponDiscount(discountProduct.getCouponProdAddList(), filter));
            }

            // Filtering Shipping Discount
            discountBundle.setCouponShipList(filteredCouponDiscount(discountBundle.getCouponShipList(), filter));
        }
        return discountBundles;
    }

    private List<CouponDiscount> filteredCouponDiscount(List<CouponDiscount> couponDiscounts, Predicate<CouponDiscount> filter) {
        return couponDiscounts.stream()
            .filter(filter)
            .collect(Collectors.toList());
    }
}
