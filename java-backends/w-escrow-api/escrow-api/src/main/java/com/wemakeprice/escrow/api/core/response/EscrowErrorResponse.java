package com.wemakeprice.escrow.api.core.response;

import com.wemakeprice.escrow.common.dto.response.EscrowApiResponse;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;

/**
 * Created by hoons on 2017. 3. 3..
 */
public class EscrowErrorResponse<T> extends EscrowApiResponse {

    public EscrowErrorResponse(EscrowApiResult result, T data) {
        super(result, data);
    }

    @Override
    public String getMessage() {
        return "Exception";
    }

    @Override
    public Object getData() {
        return ErrorResponse.create(super.getMessage(),super.getData(),super.getResultCode());
    }
}
