package com.wemakeprice.escrow.api.core.response;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by hoons on 2017. 6. 13..
 */
@Data
@EqualsAndHashCode(callSuper=false)
public class ErrorCartResponse extends BaseModel {
    private String result;
    private Object data;
    private String prodNo;
    private String optNo;
    private String remainQty;
    private String errorType;
    private int resultCode;
    private String userAgent;
    private String osType;

    public static ErrorCartResponse create(String result, Object data, int resultCode, String prodNo, String optNo, String remainQty,String errorType, String userAgent, String osType){
        ErrorCartResponse errorResponse = new ErrorCartResponse();
        errorResponse.setResult(result);
        errorResponse.setData(data);
        errorResponse.setProdNo(EscrowStringUtils.NVL(prodNo));
        errorResponse.setOptNo(EscrowStringUtils.NVL(optNo));
        errorResponse.setRemainQty(EscrowStringUtils.NVL(remainQty));
        errorResponse.setErrorType(EscrowStringUtils.NVL(errorType));
        errorResponse.setUserAgent(EscrowStringUtils.NVL(userAgent));
        errorResponse.setOsType(EscrowStringUtils.NVL(osType));

        errorResponse.setResultCode(resultCode);
        return errorResponse;
    }
}
