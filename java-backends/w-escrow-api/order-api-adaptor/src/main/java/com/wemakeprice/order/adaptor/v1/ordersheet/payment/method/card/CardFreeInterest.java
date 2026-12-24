package com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.card;

import lombok.Getter;

@Getter
public class CardFreeInterest {

    private final int basePrice;
    private final int[] freeInterestMonth;

    private CardFreeInterest(int basePrice, int[] freeInterestMonth) {
        this.basePrice = basePrice;
        this.freeInterestMonth = freeInterestMonth;
    }

    public static CardFreeInterest of(int basePrice, int[] freeInterestMonth) {
        return new CardFreeInterest(basePrice, freeInterestMonth);
    }
}