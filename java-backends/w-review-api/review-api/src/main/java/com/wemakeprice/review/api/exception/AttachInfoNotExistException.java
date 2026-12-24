package com.wemakeprice.review.api.exception;

/**
 * 첨부파일 정보가 없을 경우에 발생하는 예외.
 */
public class AttachInfoNotExistException extends RuntimeException {
    public AttachInfoNotExistException() {
    }

    public AttachInfoNotExistException(String message) {
        super(message);
    }
}
