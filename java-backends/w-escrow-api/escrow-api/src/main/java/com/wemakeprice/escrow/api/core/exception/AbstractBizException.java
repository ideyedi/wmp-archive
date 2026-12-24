package com.wemakeprice.escrow.api.core.exception;

import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;

/**
 * Created by we on 2017- 7- 13.
 * 비즈니스 Exception에 대한 추상 클래스
 */
public abstract class AbstractBizException extends RuntimeException{
    private String message;
    private EscrowApiResult escrowApiResult;

    private AbstractBizException(String message) {
        super(message);
        this.message = message;
    }

    protected AbstractBizException(EscrowApiResult escrowApiResult) {
        this(escrowApiResult.getMessage());
        this.escrowApiResult = escrowApiResult;
    }

    protected AbstractBizException(EscrowApiResult escrowApiResult, String detailMessage, String...args){
        this(escrowApiResult.getMessage(args));
        escrowApiResult.setArgs(args);
        this.escrowApiResult = escrowApiResult;
    }

    public String getMessage() {
        return message;
    }

    public EscrowApiResult getEscrowApiResult() { return escrowApiResult; }

}
