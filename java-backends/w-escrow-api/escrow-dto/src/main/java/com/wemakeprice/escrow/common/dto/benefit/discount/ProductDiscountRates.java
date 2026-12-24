package com.wemakeprice.escrow.common.dto.benefit.discount;

import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ProductDiscountRates {
    private Map<Long, ProductDiscountRate> value;

    public ProductDiscountRates(List<ProductDiscountRate> values) {
        this.value = values.stream().collect(Collectors.toMap(ProductDiscountRate::getProdNo, Function.identity()));
    }

    public static ProductDiscountRates empty() {
        return new ProductDiscountRates(Collections.emptyList());
    }

    public static ProductDiscountRates create(DiscountOrderGetDto discount, List<BenefitForOrderByProdSetDto> benefitForOrderByProdSetDtoList) {
        return new ProductDiscountRates(toDiscountRate(discount, benefitForOrderByProdSetDtoList));
    }

    public static ProductDiscountRates create(List<ProductDiscountRate> values) {
        return new ProductDiscountRates(values);
    }

    private static List<ProductDiscountRate> toDiscountRate(DiscountOrderGetDto discount, List<BenefitForOrderByProdSetDto> benefitForOrderByProdSetDtoList) {
        return benefitForOrderByProdSetDtoList.stream()
                .filter(discount::isApplicable)
                .map(r -> ProductDiscountRate.of(r.getProdNo(), discount.getDiscountRate()))
                .collect(Collectors.toList());
    }

    public int size() {
        return value.size();
    }

    public Collection<ProductDiscountRate> values() {
        return value.values();
    }

    public ProductDiscountRate getByProductNo(long productNo) {
        return value.get(productNo);
    }
}
