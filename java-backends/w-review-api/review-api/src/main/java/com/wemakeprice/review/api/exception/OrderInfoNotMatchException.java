package com.wemakeprice.review.api.exception;

/**
 * 주문정보의 주문자와 구매후기 작성자의 정보가 다를 경우 발생하는 예외.
 */
public class OrderInfoNotMatchException extends RuntimeException {
    public OrderInfoNotMatchException() {
    }

    public OrderInfoNotMatchException(String message) {
        super(message);
    }
}
