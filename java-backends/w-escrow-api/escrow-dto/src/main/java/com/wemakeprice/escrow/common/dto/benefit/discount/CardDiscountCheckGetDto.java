package com.wemakeprice.escrow.common.dto.benefit.discount;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CardDiscountCheckGetDto implements Cloneable{
    private String isUse;
    private int discountMax = 0;
    private int purchaseMin = 0;

    private List<CardDiscountInfoGetDto> discountInfo = new ArrayList<>();
}
