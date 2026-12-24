package com.wemakeprice.review.api.exception;

/**
 * 신고 정보가 없을 경우 발생하는 예외.
 */
public class ReportInfoNotExistException extends RuntimeException {
    public ReportInfoNotExistException() {
    }

    public ReportInfoNotExistException(String message) {
        super(message);
    }
}
