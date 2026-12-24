package com.wemakeprice.order.adaptor.v1;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wemakeprice.order.adaptor.v1.ordersheet.wpay.WPayApi;
import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

@Configuration
public class WPayConfiguration {
    @Value("${internal.wpay.url}")
    private String wPayUrl;

    public OkHttpClient wPayClient(SetCommonHeaderInterceptor setCommonHeaderInterceptor) {
        return new OkHttpClient.Builder()
                .addInterceptor(setCommonHeaderInterceptor)
                .connectTimeout(3, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .connectionPool(new ConnectionPool(5, 17L, TimeUnit.SECONDS))
                .build();
    }


    @Bean
    public Retrofit wPayRetrofit(SetCommonHeaderInterceptor setCommonHeaderInterceptor) {

        Gson gson = new GsonBuilder()
                .setLenient().create();

        return new Retrofit.Builder()
                .baseUrl(wPayUrl)
                .client(wPayClient(setCommonHeaderInterceptor))
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    @Bean
    public WPayApi getWPayApi(Retrofit wPayRetrofit) {
        return wPayRetrofit.create(WPayApi.class);
    }
}
