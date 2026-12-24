package com.wemakeprice.escrow.api.core.exception;

import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import lombok.extern.slf4j.Slf4j;

/**
 * Created by hoons on 2017. 2. 28..
 */
@Slf4j
public class InvalidRequestParameterException extends RuntimeException {
    private static final String DEFAULT_MESSAGE = "InvalidParam";
    private static final String MESSAGE_PREFIX = DEFAULT_MESSAGE + ": ";

    private EscrowApiResult result;

    public InvalidRequestParameterException() {
        super(DEFAULT_MESSAGE);
    }

    public InvalidRequestParameterException(String messsage) {
        super(MESSAGE_PREFIX + messsage);
    }

    public InvalidRequestParameterException(String message, Throwable cause) {
        super(MESSAGE_PREFIX + message, cause);
    }

    public InvalidRequestParameterException(Throwable cause) {
        super(cause);
    }

    public InvalidRequestParameterException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(MESSAGE_PREFIX + message, cause, enableSuppression, writableStackTrace);
    }

    public InvalidRequestParameterException(EscrowApiResult result, String detailMessage) {
        super(detailMessage);
        this.result = result;
    }

    public InvalidRequestParameterException(EscrowApiResult result) {
        super(MESSAGE_PREFIX + result.getMessage());
        this.result = result;
    }

    public EscrowApiResult getEscrowApiResult() {
        return result;
    }

    public static InvalidRequestParameterException create(EscrowApiResult result) {
        return new InvalidRequestParameterException(result, result.getMessage());
    }
}