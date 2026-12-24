package com.wemakeprice.escrow.api.service.order.discount.charge;

import com.wemakeprice.escrow.common.dto.cart.ChargeDiscount;
import com.wemakeprice.escrow.support.discount.charge.dto.CardChargeDiscountInfo;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ChargeDiscountConverter {

    private ChargeDiscountConverter() {}

    public static List<ChargeDiscount> toChargeDiscount(Optional<List<CardChargeDiscountInfo>> cardChargeDiscountInfoList) {

        return cardChargeDiscountInfoList.orElse(Collections.emptyList()).stream()
                .map(c -> ChargeDiscount.create(c.getDiscountType(), c.getDiscount(), c.getCardCode(), c.getCardName(), c.getPgKind(), c.getPgMid(), c.getPurchaseMin(), c.getDiscountMax()))
                .collect(Collectors.toList());
    }
}
