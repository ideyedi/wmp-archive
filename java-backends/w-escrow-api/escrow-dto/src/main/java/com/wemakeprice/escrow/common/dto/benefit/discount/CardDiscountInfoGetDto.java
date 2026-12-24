package com.wemakeprice.escrow.common.dto.benefit.discount;

import lombok.Data;

@Data
public class CardDiscountInfoGetDto implements Cloneable{
    private long prodNo;
    private int discountRate;
    private String paymentMethod;
}
