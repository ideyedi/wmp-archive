package com.wemakeprice.escrow.api.core.exception;

import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;

/**
 * Created by 주문개발팀 on 2019- 1- 18.
 */
public class ChatBotValidationException extends RuntimeException {

    private String message;
    private EscrowApiResult escrowApiResult;


    public ChatBotValidationException(String message) {
        super(message);
        this.message = message;
    }

    /**
     * 메세지 리턴 방식
     * @param escrowApiResult
     */
    public ChatBotValidationException(EscrowApiResult escrowApiResult) {
        this(escrowApiResult.getMessage());
        this.escrowApiResult = escrowApiResult;
    }

    /**
     * 메세지 리턴 방식
     * @param escrowApiResult
     * @param message
     */
    public ChatBotValidationException(EscrowApiResult escrowApiResult, String message) {
        this(escrowApiResult);
        this.escrowApiResult = escrowApiResult;
        this.message = message;
    }

    public String getMessage() { return message; }

    public EscrowApiResult getEscrowApiResult() { return escrowApiResult; }
}
