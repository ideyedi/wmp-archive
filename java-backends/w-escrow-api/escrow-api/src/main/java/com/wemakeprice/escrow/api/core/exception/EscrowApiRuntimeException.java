package com.wemakeprice.escrow.api.core.exception;

import lombok.extern.slf4j.Slf4j;

/**
 * Created by hoons on 2017. 2. 28..
 */
@Slf4j
public class EscrowApiRuntimeException extends RuntimeException {
    public EscrowApiRuntimeException() {
        super();
    }

    public EscrowApiRuntimeException(String message) {
        super(message);
        log.error("RuntimeException : {}", message);
    }

    public EscrowApiRuntimeException(String message, Throwable cause) {
        super(message, cause);
        log.error("RuntimeException : {}", message);
    }

    public EscrowApiRuntimeException(Throwable cause) {
        super(cause);
        log.error("RuntimeException : {}", cause);
    }

    public EscrowApiRuntimeException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
        log.error("RuntimeException : {}", message);
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}