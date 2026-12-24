package com.wemakeprice.escrow.api.core.response;

import com.wemakeprice.escrow.common.dto.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by hoons on 2017. 6. 13..
 */
@Data
@EqualsAndHashCode(callSuper=false)
public class ErrorResponse extends BaseModel {
    private String result;
    private Object data;
    private int resultCode;

    public static ErrorResponse create(String result, Object data, int resultCode){
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setResult(result);
        errorResponse.setData(data);
        errorResponse.setResultCode(resultCode);
        return errorResponse;
    }
}
