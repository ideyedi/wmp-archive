package com.wemakeprice.review.api.exception;

/**
 * 이미 작성한 구매후기를 재작성하려고 할 때 발생하는 예외.
 */
public class BuyCountException extends RuntimeException {
    public BuyCountException() {
    }

    public BuyCountException(String message) {
        super(message);
    }
}
