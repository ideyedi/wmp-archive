package com.wemakeprice.escrow.api.service.order.discount.paymentmethod.apply;

import static java.util.Collections.reverseOrder;
import static java.util.Comparator.comparing;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDto;
import com.wemakeprice.escrow.common.dto.benefit.ProdDiscountProvider;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountProduct;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.util.CollectionUtils;

/**
 * 파트너 즉시할인 + 추가 쿠폰 계산
 */
public class PartnerDirectDiscountApplier implements PaymentMethodDiscountApplier {

    @Override
    public Optional<DiscountAppliedProduct> apply(PaymentMethodDto paymentMethod, DiscountProduct discountProduct, CouponDiscountContext context) {

        List<DirectDiscount> directDiscountList = discountProduct.getDirectProdList();
        if (CollectionUtils.isEmpty(directDiscountList)) {
            return Optional.empty();
        }

        DirectDiscount directDiscount = directDiscountList.get(0);
        if (ProdDiscountProvider.PARTNER != ProdDiscountProvider.fromCode(directDiscount.getProvider())) {
            return Optional.empty();
        }

        List<DiscountAppliedProduct> prodAddCouponDiscounts = discountProduct.getCouponProdAddList().stream()
            .filter(context::isNotUse)
            .filter(paymentMethod::available)
            .map(coupon -> DiscountAppliedProduct.create(discountProduct)
                .setDirectDiscount(directDiscount)
                .setProdAddDiscount(coupon)
            )
            .filter(discountedProduct -> discountedProduct.getTotalDiscountAmt() <= discountedProduct.getTotalSalePrice())
            .collect(Collectors.toList());

        return prodAddCouponDiscounts.stream().max(
            comparing(DiscountAppliedProduct::getTotalDiscountAmt)
                .thenComparing(DiscountAppliedProduct::getValidSecond, reverseOrder())
                .thenComparing(DiscountAppliedProduct::getCouponNoPriority, reverseOrder()));
    }
}
