package com.wemakeprice.order.adaptor.v1.ordersheet.purchase;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Refund {
    // 환불수단(계좌:ACCOUNT,포인트:POINT)
    private String refundType;
    // 은행코드
    private String bankCode;
    // 은행명
    private String bankName;
    // 계좌번호
    private String accountNumber;
    // 예금주
    private String userName;
}
