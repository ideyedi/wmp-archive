package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CardFreeInterestResponse {
    private String methodNm;
    private String imgUrl;
    private List<CardFreeInterest> freeInterests;
}


