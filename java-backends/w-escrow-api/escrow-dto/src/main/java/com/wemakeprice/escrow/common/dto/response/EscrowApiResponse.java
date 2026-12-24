package com.wemakeprice.escrow.common.dto.response;

/**
 * Created by hoons on 2017. 3. 3..
 */
public class EscrowApiResponse<T> {

    private EscrowApiResult result;
    private T data;

    protected EscrowApiResponse() {}

    public EscrowApiResponse(EscrowApiResult result, T data) {
        this.result = result;
        this.data = data;
    }

    public int getResultCode() {
        return result.getResultCode();
    }

    public String getMessage() {
        return result.getMessage();
    }

    public T getData() {
        return data;
    }
}
