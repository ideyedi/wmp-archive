package com.wemakeprice.escrow.api.core.response;

import lombok.Data;

@Data
public class EscrowResult {

    private ErrorResponse data;
    private int resultCode;
    private String message;

    public static EscrowResult create (String message, String data, int resultCode){
        EscrowResult escrowResult = new EscrowResult();
        escrowResult.setData(ErrorResponse.create(message, data, resultCode));
        escrowResult.setResultCode(resultCode);
        escrowResult.setMessage("Exception");
        return escrowResult;
    }
}
