package com.wemakeprice.escrow.support.configuration;

import com.wemakeprice.escrow.support.http.HttpUtil;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

public class ClientIpInjectInterceptor implements Interceptor {
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request().newBuilder()
                .addHeader("wmp-client-ip", HttpUtil.getIPFromRequest()).build();
        return chain.proceed(request);
    }
}
