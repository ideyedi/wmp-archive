package com.wemakeprice.escrow.support.discount.charge.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class ChargeDiscountResponse {
    private List<CardChargeDiscountInfo> data;
}
