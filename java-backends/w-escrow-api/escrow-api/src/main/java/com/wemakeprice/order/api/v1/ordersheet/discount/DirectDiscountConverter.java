package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;

import java.util.List;
import java.util.stream.Collectors;

public class DirectDiscountConverter {
    private DirectDiscountConverter() {
    }

    public static List<DirectDiscount> fromDiscountOrder(List<DiscountOrderGetDto> discountOrderGetDtos) {
        return discountOrderGetDtos.stream()
                .map(DirectDiscountConverter::fromDiscountOrder)
                .collect(Collectors.toList());
    }

    public static DirectDiscount fromDiscountOrder(DiscountOrderGetDto discountOrderGetDto) {
        DirectDiscount directDiscount = DirectDiscount.builder()
                .name(discountOrderGetDto.getDiscountNm())
                .discountType(DiscountType.from(discountOrderGetDto.getDiscountType()))
                .salePriceDiscount(discountOrderGetDto.getSalePriceDiscount())
                .discountPrice(discountOrderGetDto.getDiscountPrice())
                .discountRate(discountOrderGetDto.getDiscountRate())
                .discountMax(discountOrderGetDto.getDiscountMax())
                .purchaseMin(discountOrderGetDto.getPurchaseMin())
                .paymentMethod(discountOrderGetDto.getPaymentMethod())
                .paymentMethodNm(discountOrderGetDto.getPaymentMethodNm())
                .build();
        directDiscount.setProvider(discountOrderGetDto.getProvider());
        directDiscount.setDiscountNo(discountOrderGetDto.getDiscountNo());
        directDiscount.setDiscountKind(discountOrderGetDto.getDiscountKind());
        return directDiscount;
    }
}
