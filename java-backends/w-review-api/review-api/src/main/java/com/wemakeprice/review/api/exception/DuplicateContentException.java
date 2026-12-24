package com.wemakeprice.review.api.exception;

/**
 * 구매후기 내용에 중복 문자 입력이 검출되었을 경우 발생하는 예외.
 */
public class DuplicateContentException extends RuntimeException {
    public DuplicateContentException() {
    }

    public DuplicateContentException(String message) {
        super(message);
    }
}
