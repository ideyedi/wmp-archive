package com.wemakeprice.review.api.exception;

/**
 * 자신의 구매후기가 아닌 구매후기를 수정할 경우 발생하는 예외.
 */
public class ModifySelfException extends RuntimeException {
    public ModifySelfException() {
    }

    public ModifySelfException(String message) {
        super(message);
    }
}
