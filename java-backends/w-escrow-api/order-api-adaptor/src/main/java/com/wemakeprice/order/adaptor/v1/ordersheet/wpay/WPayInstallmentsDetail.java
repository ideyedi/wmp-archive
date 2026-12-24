package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class WPayInstallmentsDetail {
    /**
     * 할부개월 수
     */
    private String month;

    /**
     * 무이자 할부 여부 (Y → 무이자)
     */
    private String interestFreeYn;

    /**
     * 할부 최소 금액 (5만원이상 무이자 할부 / 30만원이상 무이자 할부)
     */
    private long interestFreeMinAt;

    /**
     * 부분무이자 할부 일 경우 전달, 전달되는 값이 무이자 (12개월 무이자 할부 중 2/3/4/5 무이자) ex) 2/3/4/5
     */
    private String partInstallments;
}
