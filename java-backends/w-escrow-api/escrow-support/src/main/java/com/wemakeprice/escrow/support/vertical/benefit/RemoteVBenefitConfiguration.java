package com.wemakeprice.escrow.support.vertical.benefit;

import com.wemakeprice.escrow.support.configuration.RestClientConfiguration;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import retrofit2.Converter;
import retrofit2.Retrofit;

@Configuration
@Import(RestClientConfiguration.class)
public class RemoteVBenefitConfiguration {

    @Value("${internal.v-benefit.url}")
    private String vBenefitURI;

    @Bean
    public Retrofit vBenefitRetrofit(@Qualifier("middleClient") OkHttpClient middleClient, @Qualifier("supportConverterFactory") Converter.Factory supportConverterFactory) {
        return new Retrofit.Builder()
            .baseUrl(vBenefitURI)
            .client(middleClient)
            .addConverterFactory(supportConverterFactory)
            .build();
    }

    @Bean
    public RemoteVBenefitApi getRemoteVBenefitApi(Retrofit vBenefitRetrofit) {
        return vBenefitRetrofit.create(RemoteVBenefitApi.class);
    }
}
