package com.wemakeprice.escrow.common.dto.response;

/**
 * Created by hoons on 2017. 8. 8..
 */
public class EscorwApiWebResponse<T> {
    private EscrowApiResult result;
    private T data;

    protected EscorwApiWebResponse() {
            }

    public EscorwApiWebResponse(EscrowApiResult result, T data) {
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


