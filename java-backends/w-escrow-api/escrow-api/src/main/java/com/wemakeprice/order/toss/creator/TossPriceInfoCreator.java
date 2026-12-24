package com.wemakeprice.order.toss.creator;

import com.wemakeprice.escrow.common.dto.toss.cart.TossCartProduct;
import com.wemakeprice.escrow.common.dto.toss.cart.TossCartProductOption;
import com.wemakeprice.escrow.common.dto.toss.price.TossPriceInfo;
import com.wemakeprice.escrow.common.dto.toss.price.TossPriceInfoDeliveryFee;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TossPriceInfoCreator {

    public static TossPriceInfo empty() {
        return TossPriceInfo.builder()
            .productPriceInfo(Collections.emptyList())
            .totalDeliveryFeeInfo(Collections.emptyList())
            .build();
    }

    public static TossPriceInfo from(List<TossCartProduct> cartProducts) {
        BigDecimal totalOriginalPrice = makeTotalOriginalPrice(cartProducts);
        BigDecimal totalDiscountAmount = makeTotalDiscountAmount(cartProducts);
        BigDecimal totalPrice = makeTotalPrice(cartProducts);
        List<TossPriceInfoDeliveryFee> totalDeliveryFeeInfo = makeTotalDeliveryFeeInfo(cartProducts);

        return TossPriceInfo.builder()
            .totalOriginalPrice(totalOriginalPrice.longValue())
            .totalDeliveryFeeInfo(totalDeliveryFeeInfo)
            .totalDiscountAmount(totalDiscountAmount.longValue())
            .expectCouponDiscountAmount(0L)
            .fee(0L)
            .totalPrice(totalPrice.longValue())
            .build();
    }

    private static BigDecimal makeTotalOriginalPrice(List<TossCartProduct> cartProducts) {
        return cartProducts.stream()
            .flatMap(p -> p.getOptions().stream())
            .map(TossCartProductOption::getOriginalPrice)
            .map(BigDecimal::valueOf)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal makeTotalDiscountAmount(List<TossCartProduct> cartProducts) {
        BigDecimal discountAmount = cartProducts.stream()
            .map(TossCartProduct::getDiscountAmount)
            .map(BigDecimal::valueOf)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal productDiscountAmount = cartProducts.stream()
            .map(TossCartProduct::getProductDiscountAmount)
            .map(BigDecimal::valueOf)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal couponDiscountAmount = BigDecimal.ZERO;
        return discountAmount.add(productDiscountAmount).add(couponDiscountAmount);
    }

    private static List<TossPriceInfoDeliveryFee> makeTotalDeliveryFeeInfo(List<TossCartProduct> cartProducts) {
        return cartProducts.stream()
            .collect(Collectors.groupingBy(TossCartProduct::getBrandName, Collectors.summarizingLong(TossCartProduct::getDeliveryFee)))
            .entrySet()
            .stream()
            .map(e -> TossPriceInfoDeliveryFee.create(e.getKey(), e.getValue().getSum()))
            .collect(Collectors.toList());
    }

    private static BigDecimal makeTotalPrice(List<TossCartProduct> cartProducts) {
        return cartProducts.stream()
            .flatMap(p -> p.getOptions().stream())
            .map(TossCartProductOption::getPrice)
            .map(BigDecimal::valueOf)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
