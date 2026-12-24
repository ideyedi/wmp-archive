package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChargeDiscountResponse {
    private String discountType;    // 할인방법:정액/정률
    private long discount;        // 할인율/할인금액
    private String cardCode;        // 카드코드
    private String cardName;        // 카드명
    private String pgKind;          // PG종류
    private String pgMid;           // PG상점ID
    private int purchaseMin;           // 최소구매금액
    private int discountMax;
}
