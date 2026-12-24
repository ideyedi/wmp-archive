package com.wemakeprice.escrow.support.exception;

import lombok.Getter;

@Getter
public class SupportException extends RuntimeException {
    private SupportError error;

    public SupportException(SupportError error, String message) {
        super(message);
        this.error = error;
    }

    public static SupportException create(SupportError error, String message) {
        return new SupportException(error, message);
    }

    public static SupportException create(SupportError error) {
        return new SupportException(error, error.getMessage());
    }

    public String getErrorCode() {
        return error.getCode();
    }
}
