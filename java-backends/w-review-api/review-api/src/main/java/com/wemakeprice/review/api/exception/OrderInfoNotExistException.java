package com.wemakeprice.review.api.exception;

/**
 * 주문정보가 없을 경우 발생하는 예외.
 */
public class OrderInfoNotExistException extends RuntimeException {
    public OrderInfoNotExistException() {
    }

    public OrderInfoNotExistException(String message) {
        super(message);
    }
}
