package com.wemakeprice.escrow.support.wmember;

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
public class MemberConfiguration {
    @Value("${internal.wmember.url}")
    private String wMemberURI;

    @Bean
    public Retrofit memberRetrofit(OkHttpClient shortNoVipHeaderClient) {

        Gson gson = new GsonBuilder()
                .setLenient().create();

        return new Retrofit.Builder()
                .baseUrl(wMemberURI)
                .client(shortNoVipHeaderClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }
    @Bean
    public RemoteMemberApi getRemoteMemberApi(Retrofit memberRetrofit) {
        return memberRetrofit.create(RemoteMemberApi.class);
    }
}
