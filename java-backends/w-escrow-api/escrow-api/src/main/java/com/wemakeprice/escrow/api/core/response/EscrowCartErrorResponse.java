package com.wemakeprice.escrow.api.core.response;

import com.wemakeprice.escrow.api.core.response.ErrorCartResponse;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;

/**
 * Created by hoons on 2017. 3. 3..
 */
public class EscrowCartErrorResponse<T> {

    private String result;
    private T data;
    private int resultCode;
    private String message;
    private String prodNo;
    private String optNo;
    private String remainQty;
    private String errorType;
    private String userAgent;
    private String osType;

    public EscrowCartErrorResponse(EscrowApiResult result, T data, String...args)
    {
        this.result = result.getMessage(args);
        this.data = data;
        this.resultCode = result.getResultCode();
        this.prodNo = result.getProdNo();
        this.optNo = result.getOptNo();
        this.remainQty = result.getRemainQty();
        this.errorType = result.getErrorType();
        this.userAgent = result.getUserAgent();
        this.osType = result.getOsType();
    }

    public String getMessage() {
        return "Exception";
    }

    public Object getData() { return ErrorCartResponse.create(this.result, this.data,this.resultCode,this.prodNo,this.optNo,this.remainQty,this.errorType,this.userAgent,this.osType);
    }
}
