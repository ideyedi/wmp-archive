package com.wemakeprice.escrow.common.dto.common;

import lombok.Data;

/**
 * Created by hoons on 2017. 8. 24..
 */
@Data
public class HeaderSetParam {
    int httpStatus;
    String resourceApi;
    String resourceUrl;

    public static HeaderSetParam create(int httpStatus, String resourceApi, String resourceUrl){
        HeaderSetParam headerSetParam = new HeaderSetParam();
        headerSetParam.setHttpStatus(httpStatus);
        headerSetParam.setResourceApi(resourceApi);
        headerSetParam.setResourceUrl(resourceUrl);

        return headerSetParam;
    }
}
