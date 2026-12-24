package com.wemakeprice.escrow.api.config.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wemakeprice.escrow.api.service.api.DealApi;
import com.wemakeprice.escrow.support.configuration.RestClientConfiguration;
import com.wemakeprice.green.web.client.ResourceRouteConfigure;
import lombok.RequiredArgsConstructor;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

@Import(RestClientConfiguration.class)
@RequiredArgsConstructor
@Configuration
public class DealApiConfig {

    private final ResourceRouteConfigure resourceRouteConfigure;

    @Bean
    public Retrofit dealRetrofit(OkHttpClient longClient) {
        Gson gson = new GsonBuilder()
            .setLenient()
            .create();

        return new Retrofit.Builder()
            .baseUrl(resourceRouteConfigure.getUrl("deal"))
            .client(longClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build();
    }

    @Bean
    public DealApi getDealApi(@Qualifier("dealRetrofit") Retrofit dealRetrofit) {
        return dealRetrofit.create(DealApi.class);
    }
}
