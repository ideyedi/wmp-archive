package com.wemakeprice.escrow.support.shipping;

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
public class ShippingConfiguration {

    @Value("${internal.shipping.url}")
    private String shippingURI;

    @Bean
    public Retrofit shippingRetrofit(OkHttpClient shortNoVipHeaderClient) {

        Gson gson = new GsonBuilder()
                .setLenient().create();

        return new Retrofit.Builder()
                .baseUrl(shippingURI)
                .client(shortNoVipHeaderClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }
    @Bean
    public RemoteShippingApi getRemoteShippingApi(Retrofit shippingRetrofit) {
        return shippingRetrofit.create(RemoteShippingApi.class);
    }


}
