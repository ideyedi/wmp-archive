package com.wemakeprice.escrow.support.address;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wemakeprice.escrow.support.configuration.RestClientConfiguration;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

@Configuration
@Import(RestClientConfiguration.class)
public class AddressConfiguration {
    @Value("${internal.address.url}")
    private String addressURI;

    @Bean
    public Retrofit addressRetrofit(@Qualifier("middleClient") OkHttpClient middleClient) {
        Gson gson = new GsonBuilder()
                .setLenient().create();

        return new Retrofit.Builder()
                .baseUrl(addressURI)
                .client(middleClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    @Bean
    public RemoteAddressApi getRemoteAddressApi(Retrofit addressRetrofit) {
        return addressRetrofit.create(RemoteAddressApi.class);
    }
}
