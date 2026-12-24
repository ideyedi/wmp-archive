package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountProduct;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;

import java.util.List;
import java.util.Optional;

/**
 * 즉시할인 계산
 */
public class DirectDiscount implements DiscountPolicy {
    @Override
    public Optional<AutoDiscountProduct> apply(OrderCoupon item, AutoDiscountContext context) {
        List<DiscountOrderGetDto> directProdList = item.getDirectProdList();
        if (directProdList.isEmpty()) {
            return Optional.empty();
        }

        //즉시할인은 하나만 존재. (앞단에서 제휴/상품 중 우선순위 높은거 하나 전달)
        AutoDiscountProduct autoDiscountProduct = AutoDiscountProduct.create(item);
        autoDiscountProduct.setDirectDiscount(directProdList.get(0));
        return Optional.of(autoDiscountProduct);
    }
}
