package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CardFreeInterest {
    private int basePrice;
    private int[] freeInterestMonth;
}