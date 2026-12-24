package com.wemakeprice.review.api.exception;

/**
 * 구매후기의 작성자가 아닌데 수정 또는 삭제하려고 할 때 발생하는 예외.
 */
public class WriterAuthException extends RuntimeException {
    public WriterAuthException() {
    }

    public WriterAuthException(String message) {
        super(message);
    }
}
