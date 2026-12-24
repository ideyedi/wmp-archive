package com.wemakeprice.escrow.support;

import lombok.extern.slf4j.Slf4j;
import okhttp3.ResponseBody;
import retrofit2.Response;

import java.io.IOException;
import java.util.Optional;

@Slf4j
public class ResponseUtils {
    private ResponseUtils() {}

    public static  <T> Optional<T> ofOptional(Response<CommonResponse<T>> response) {
        if(response.raw().isSuccessful() &&  response.body() != null){
            return Optional.of(response.body().getData());
        }

        return ofEmpty(response.errorBody());
    }

    private static <T> Optional<T> ofEmpty(ResponseBody responseErrorBody) {
        if (responseErrorBody != null) {
            try {
                log.error("{}", new String(responseErrorBody.bytes()));
            } catch (IOException e) {
                log.error(e.getMessage(), e);
            }
        }
        return Optional.empty();
    }
}
