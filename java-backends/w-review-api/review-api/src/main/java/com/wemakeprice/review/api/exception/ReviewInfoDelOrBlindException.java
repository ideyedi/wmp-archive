package com.wemakeprice.review.api.exception;

/**
 * review_seq 에 해당하는 구매후기 정보가 삭제되거나 블라인드 처리 된 경우 예외 발생.
 */
public class ReviewInfoDelOrBlindException extends RuntimeException{
    public ReviewInfoDelOrBlindException() {
    }

    public ReviewInfoDelOrBlindException(String message) {
        super(message);
    }
}
