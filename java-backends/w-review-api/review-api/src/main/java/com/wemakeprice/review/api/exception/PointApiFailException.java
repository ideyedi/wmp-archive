package com.wemakeprice.review.api.exception;

/**
 * 포인트 API 호출 시 발생하는 예외.
 */
public class PointApiFailException extends RuntimeException{
    public PointApiFailException() {
    }

    public PointApiFailException(String message) {
        super(message);
    }
}
