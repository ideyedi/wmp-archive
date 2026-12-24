package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
public class OrderSheetCartDiscountFilter {

    public List<CouponDiscount> filter(List<CouponDiscount> couponDiscounts, Predicate<CouponDiscount> filter) {
        if (filter == null) {
            return couponDiscounts;
        }

        return couponDiscounts.stream()
                .filter(filter)
                .collect(Collectors.toList());
    }
}
