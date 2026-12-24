package com.wemakeprice.escrow.common.dto.response;

/**
 * Created by hoons on 2017. 3. 3..
 */
public class EscrowSuccessResponse<T> extends EscrowApiResponse<T> {

    public EscrowSuccessResponse(T data) {
        super(EscrowApiResult.SUCCESS, data);
    }
}
