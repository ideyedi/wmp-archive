package com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDto;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import java.util.Optional;

/**
 * 가장 할인이 높은 할인을 적용
 */
public interface PaymentMethodDiscountApplier {

    Optional<DiscountAppliedProduct> apply(PaymentMethodDto paymentMethod, DiscountProduct discountProduct, CouponDiscountContext context);
}
