package com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDto;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import java.util.List;
import java.util.Optional;
import org.springframework.util.CollectionUtils;

/**
 * 즉시할인 계산
 */
public class DirectDiscountApplier implements PaymentMethodDiscountApplier {

    @Override
    public Optional<DiscountAppliedProduct> apply(PaymentMethodDto paymentMethod, DiscountProduct discountProduct, CouponDiscountContext context) {

        List<DirectDiscount> directDiscountList = discountProduct.getDirectProdList();
        if (CollectionUtils.isEmpty(directDiscountList)) {
            return Optional.empty();
        }

        // 즉시할인은 하나만 존재. (앞단에서 제휴/상품 중 우선순위 높은거 하나 전달)
        DiscountAppliedProduct discountAppliedProduct = DiscountAppliedProduct.create(discountProduct)
            .setDirectDiscount(directDiscountList.get(0));
        return Optional.of(discountAppliedProduct);
    }
}
