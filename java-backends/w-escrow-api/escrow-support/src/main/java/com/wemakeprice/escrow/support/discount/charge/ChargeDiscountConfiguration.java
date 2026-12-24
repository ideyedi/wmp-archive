package com.wemakeprice.escrow.support.discount.charge;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wemakeprice.escrow.support.configuration.RestClientConfiguration;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

@Configuration
@Import(RestClientConfiguration.class)
public class ChargeDiscountConfiguration {
    @Value("${internal.discount.url}")
    private String discountURI;

    @Bean
    public Retrofit discountRetrofit(OkHttpClient shortClient) {

        Gson gson = new GsonBuilder()
                .setLenient().create();

        return new Retrofit.Builder()
                .baseUrl(discountURI)
                .client(shortClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    @Bean
    public RemoteChargeDiscountApi getRemoteDiscountApi(Retrofit discountRetrofit) {
        return discountRetrofit.create(RemoteChargeDiscountApi.class);
    }
}
