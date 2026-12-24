package com.wemakeprice.review.api.exception;

/**
 * 상품 정보가 없을 경우 발생하는 예외.
 */
public class ProdInfoNotExistException extends RuntimeException {
    public ProdInfoNotExistException() {
    }

    public ProdInfoNotExistException(String message) {
        super(message);
    }
}
