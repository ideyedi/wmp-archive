package com.wemakeprice.review.api.exception;

/**
 * 판매자가 자신이 판매하는 상품에 후기 등록하는 경우 발생하는 예외.
 */
public class SellerException extends RuntimeException {
    public SellerException() {
    }

    public SellerException(String message) {
        super(message);
    }
}
