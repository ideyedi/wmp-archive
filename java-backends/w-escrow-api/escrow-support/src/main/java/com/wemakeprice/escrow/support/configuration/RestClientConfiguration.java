package com.wemakeprice.escrow.support.configuration;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wemakeprice.escrow.support.configuration.gson.CodeEnumTypeAdapterFactory;
import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import retrofit2.Converter;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

@Configuration
public class RestClientConfiguration {

    @Bean
    public OkHttpClient shortNoVipHeaderClient() {
        return new OkHttpClient.Builder()
                .connectionPool(defaultConnectionPool())
                .connectTimeout(1, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .writeTimeout(5, TimeUnit.SECONDS)
                .build();
    }

    @Bean
    public OkHttpClient shortClient() {
        return new OkHttpClient.Builder()
                .addInterceptor(setMemberShipInterceptor())
                .connectionPool(defaultConnectionPool())
                .connectTimeout(1, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .writeTimeout(5, TimeUnit.SECONDS)
                .build();
    }

    @Bean
    public OkHttpClient middleClient() {
        return new OkHttpClient.Builder()
                .addInterceptor(setCommonHeaderInterceptor())
                .connectionPool(defaultConnectionPool())
                .connectTimeout(3, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    @Bean
    public OkHttpClient longClient() {
        return new OkHttpClient.Builder()
                .connectionPool(defaultConnectionPool())
                .connectTimeout(3, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();
    }

    @Bean
    public Converter.Factory supportConverterFactory(CodeEnumTypeAdapterFactory codeEnumTypeAdapterFactory) {
        Gson gson = new GsonBuilder().setLenient()
                .registerTypeAdapterFactory(codeEnumTypeAdapterFactory)
                .create();
        return GsonConverterFactory.create(gson);
    }

    @Bean
    public SetCommonHeaderInterceptor setCommonHeaderInterceptor(){
        return new SetCommonHeaderInterceptor();
    }

    @Bean
    public SetMembershipInterceptor setMemberShipInterceptor(){
        return new SetMembershipInterceptor();
    }

    @Bean
    public CodeEnumTypeAdapterFactory codeEnumTypeAdapterFactory() {
        return new CodeEnumTypeAdapterFactory();
    }

    public static ConnectionPool defaultConnectionPool() {
        return new ConnectionPool(5, 17, TimeUnit.SECONDS);
    }
}
