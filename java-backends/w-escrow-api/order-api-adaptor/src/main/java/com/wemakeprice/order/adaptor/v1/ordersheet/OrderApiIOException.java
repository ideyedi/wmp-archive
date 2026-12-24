package com.wemakeprice.order.adaptor.v1.ordersheet;

public class OrderApiIOException extends RuntimeException {
    public OrderApiIOException(Exception e) {
        super(e);
    }
}
