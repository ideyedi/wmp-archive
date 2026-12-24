package com.wemakeprice.order.adaptor.v1.ordersheet;

/**
 * 주문서 유형
 */
public enum PurchaseType {
    NORMAL,     //일반
    TICKET,     //티켓
    LOCAL,      //지역상품
    MART;        //당일배송

    public boolean ticketOrLocal() {
        return this == PurchaseType.TICKET || this == PurchaseType.LOCAL;
    }

    public boolean notTicketLocal() {
        return this != PurchaseType.TICKET && this != PurchaseType.LOCAL;
    }
}
