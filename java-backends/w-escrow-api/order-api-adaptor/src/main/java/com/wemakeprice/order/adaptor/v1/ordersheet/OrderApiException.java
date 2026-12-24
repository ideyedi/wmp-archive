package com.wemakeprice.order.adaptor.v1.ordersheet;

import okhttp3.ResponseBody;
import org.apache.commons.lang3.StringUtils;
import retrofit2.Response;

public class OrderApiException extends RuntimeException {

    public OrderApiException(Throwable e) {
        super(e);
    }

    public OrderApiException(String msg) {
        super(msg);
    }

    public OrderApiException(Response<?> response) {
        super(extractErrorMessage(response.errorBody()));
    }

    public static String extractErrorMessage(ResponseBody responseBody) {
        try {
            return responseBody == null ? StringUtils.EMPTY : responseBody.string();
        } catch (Exception e) {
            return StringUtils.EMPTY;
        }
    }
}

