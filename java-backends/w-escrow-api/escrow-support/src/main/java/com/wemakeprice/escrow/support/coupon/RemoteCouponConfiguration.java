package com.wemakeprice.escrow.support.coupon;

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
public class RemoteCouponConfiguration {

    @Value("${internal.coupon.url}")
    private String couponURI;

    //TODO 쿠폰빌링팀과 timeout 확인
    @Bean
    public Retrofit couponRetrofit(@Qualifier("middleClient") OkHttpClient middleClient, @Qualifier("supportConverterFactory") Converter.Factory supportConverterFactory) {
        return new Retrofit.Builder()
                .baseUrl(couponURI)
                .client(middleClient)
                .addConverterFactory(supportConverterFactory)
                .build();
    }

    @Bean
    public RemoteCouponApi getRemoteCouponApi(Retrofit couponRetrofit) {
        return couponRetrofit.create(RemoteCouponApi.class);
    }

    @Bean
    public Retrofit exceptCouponRetrofit(@Qualifier("shortNoVipHeaderClient") OkHttpClient shortNoVipHeaderClient, @Qualifier("supportConverterFactory") Converter.Factory supportConverterFactory) {
        return new Retrofit.Builder()
                .baseUrl(couponURI)
                .client(shortNoVipHeaderClient)
                .addConverterFactory(supportConverterFactory)
                .build();
    }

    @Bean
    public RemoteExceptCouponApi getExceptCouponRetrofit(Retrofit exceptCouponRetrofit) {
        return exceptCouponRetrofit.create(RemoteExceptCouponApi.class);
    }
}
