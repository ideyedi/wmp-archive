package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderSheetDiscountCalculator {
    public int calculateCouponCount( List<DiscountBundle> discountBundles){
        return discountBundles.stream()
                .mapToInt(discountBundle -> {
                    int shipDiscountSize = discountBundle.getCouponShipList().size();
                    int discountBundleSize = discountBundle.getDiscountProducts().stream()
                            .mapToInt(discountProduct -> discountProduct.getCouponProdAddList().size() +
                                    discountProduct.getCouponProdBasicList().size() +
                                    discountProduct.getDirectProdList().size())
                            .sum();
                    return shipDiscountSize + discountBundleSize;
                })
                .sum();
    }
}
