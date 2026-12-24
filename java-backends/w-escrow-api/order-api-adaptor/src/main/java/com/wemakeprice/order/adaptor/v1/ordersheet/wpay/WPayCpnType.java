package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

/**
 * 위메프페이 쿠폰 종류
 * DCMN : 금액 할인 쿠폰
 * DCPS : 비율 할인 쿠폰
 * PTMN : 금액 적립 쿠폰
 * PTPS : 비율 적립 쿠폰
 */
public enum WPayCpnType {
    PTPS,
    PTMN,
    DCPS,
    DCMN
}
