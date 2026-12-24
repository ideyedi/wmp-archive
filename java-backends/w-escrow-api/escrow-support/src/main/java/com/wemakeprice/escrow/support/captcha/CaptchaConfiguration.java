package com.wemakeprice.escrow.support.captcha;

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
public class CaptchaConfiguration {
    @Value("${internal.member.url}")
    private String memberURI;

    @Bean
    public Retrofit captchaRetrofit(@Qualifier("middleClient") OkHttpClient middleClient) {
        Gson gson = new GsonBuilder()
                .setLenient().create();

        return new Retrofit.Builder()
                .baseUrl(memberURI)
                .client(middleClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    @Bean
    public RemoteCaptchaApi getRemoteCaptchaApi(Retrofit captchaRetrofit) {
        return captchaRetrofit.create(RemoteCaptchaApi.class);
    }
}
