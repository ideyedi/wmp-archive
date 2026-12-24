package com.wemakeprice.review.api.exception;

/**
 * 로그인 유저가 아닌 경우 예외 발생.
 */
public class LoginUserInfoNotExistException extends RuntimeException {
    public LoginUserInfoNotExistException() {
    }

    public LoginUserInfoNotExistException(String message) {
        super(message);
    }
}
