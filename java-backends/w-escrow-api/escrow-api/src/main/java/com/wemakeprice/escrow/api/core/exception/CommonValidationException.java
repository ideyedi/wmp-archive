package com.wemakeprice.escrow.api.core.exception;

import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;

/**
 * Created by 주문개발팀 on 2019- 1- 30
 */
public class CommonValidationException extends RuntimeException {

    private String message;
    private EscrowApiResult escrowApiResult;


    public CommonValidationException(String message) {
        super(message);
        this.message = message;
    }

    /**
     * 메세지 리턴 방식
     * @param escrowApiResult
     */
    public CommonValidationException(EscrowApiResult escrowApiResult) {
        this(escrowApiResult.getMessage());
        this.escrowApiResult = escrowApiResult;
    }

    /**
     * 메세지 리턴 방식
     * @param escrowApiResult
     * @param message
     */
    public CommonValidationException(EscrowApiResult escrowApiResult, String message) {
        this(message);
        this.escrowApiResult = escrowApiResult;
    }

    public String getMessage() { return message; }

    public EscrowApiResult getEscrowApiResult() { return escrowApiResult; }
}
