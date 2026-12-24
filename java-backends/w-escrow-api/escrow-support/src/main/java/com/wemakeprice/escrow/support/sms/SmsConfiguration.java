package com.wemakeprice.escrow.support.sms;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wemakeprice.escrow.support.configuration.ClientIpInjectInterceptor;
import com.wemakeprice.escrow.support.configuration.RestClientConfiguration;
import com.wemakeprice.escrow.support.configuration.SetMembershipInterceptor;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

@Configuration
@Import(RestClientConfiguration.class)
public class SmsConfiguration {
    @Value("${internal.member.url}")
    private String smsUrl;

    @Bean
    public OkHttpClient shortClientForSmsAdaptor(SetMembershipInterceptor setMembershipInterceptor) {
        return new OkHttpClient.Builder()
                .connectionPool(RestClientConfiguration.defaultConnectionPool())
                .connectTimeout(1, TimeUnit.MINUTES)
                .readTimeout(5, TimeUnit.SECONDS)
                .writeTimeout(5, TimeUnit.SECONDS)
                .addInterceptor(new ClientIpInjectInterceptor())
                .addInterceptor(setMembershipInterceptor)
                .build();
    }

    @Bean
    public Retrofit smsRetrofit(OkHttpClient shortClientForSmsAdaptor) {

        Gson gson = new GsonBuilder()
                .setLenient().create();

        return new Retrofit.Builder()
                .baseUrl(smsUrl)
                .client(shortClientForSmsAdaptor)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    @Bean
    public RemoteSmsApi getRemoteSmsApi(Retrofit smsRetrofit) {
        return smsRetrofit.create(RemoteSmsApi.class);
    }

}
