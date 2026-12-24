package com.wemakeprice.escrow.api.service.order.discount.auto.apply;

import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountProduct;
import com.wemakeprice.escrow.common.dto.benefit.ProdDiscountProvider;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.Collections.reverseOrder;
import static java.util.Comparator.comparing;

/**
 * 파트너 즉시할인 + 추가 쿠폰 계산
 */
public class PartnerDirectDiscount implements DiscountPolicy {
    @Override
    public Optional<AutoDiscountProduct> apply(OrderCoupon item, AutoDiscountContext context) {
        List<DiscountOrderGetDto> directProdList = item.getDirectProdList();
        if (directProdList.isEmpty()) {
            return Optional.empty();
        }

        DiscountOrderGetDto discountOrderGetDto = directProdList.get(0);
        if (ProdDiscountProvider.PARTNER != ProdDiscountProvider.fromCode(discountOrderGetDto.getProvider())) {
            return Optional.empty();
        }

        List<AutoDiscountProduct> addCouponDiscounts = item.getCouponProdAddList().stream()
                .filter(context::isNotUse)
                .filter(c -> StringUtils.isBlank(c.getParentMethodCd()))    // 결재수단 쿠폰 제외
                .map(d -> {
                    AutoDiscountProduct discountCase = AutoDiscountProduct.create(item);
                    discountCase.setDirectDiscount(discountOrderGetDto);
                    discountCase.setAddCoupon(d);
                    return discountCase;
                })
                .collect(Collectors.toList());

        return addCouponDiscounts.stream().max(
                comparing(AutoDiscountProduct::getTotalDiscountAmt)
                        .thenComparing(AutoDiscountProduct::getValidSecond, reverseOrder())
                        .thenComparing(AutoDiscountProduct::getCouponNoPriority, reverseOrder()));
    }
}
