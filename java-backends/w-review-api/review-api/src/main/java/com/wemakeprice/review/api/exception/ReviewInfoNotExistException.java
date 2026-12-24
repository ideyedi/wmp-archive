package com.wemakeprice.review.api.exception;

/**
 * review_seq 에 해당하는 구매후기 정보가 없을 경우 예외 발생.
 */
public class ReviewInfoNotExistException extends RuntimeException {
    public ReviewInfoNotExistException() {
    }

    public ReviewInfoNotExistException(String message) {
        super(message);
    }
}
