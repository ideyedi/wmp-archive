package com.wemakeprice.order.adaptor.v1;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountApi;
import com.wemakeprice.order.adaptor.v1.ordersheet.display.DisplayApi;
import com.wemakeprice.order.adaptor.v1.ordersheet.friendrecommend.FriendRecommendApi;
import com.wemakeprice.order.adaptor.v1.ordersheet.partner.PartnerApi;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.PaymentApi;
import com.wemakeprice.order.adaptor.v1.ordersheet.point.PointApi;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.ProductApi;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.UserApi;
import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

@Configuration
public class OrderConfiguration {

    @Value("${internal.escrow.url}")
    private String escrowUrl;

    @Bean
    public Retrofit orderRetrofit() {

        Gson gson = new GsonBuilder()
                .setLenient().create();

        return new Retrofit.Builder()
                .baseUrl(escrowUrl)
                .client(adaptorMiddleClient())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    @Bean
    public Retrofit adaptorDiscountRetrofit() {

        Gson gson = new GsonBuilder()
                .setLenient().create();

        return new Retrofit.Builder()
                .baseUrl(escrowUrl)
                .client(adaptorMiddleClient())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }
    @Bean
    public OkHttpClient adaptorMiddleClient() {
        return new OkHttpClient.Builder()
                .addInterceptor(adaptorSetCommonHeaderInterceptor())
                .connectTimeout(3, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .connectionPool(new ConnectionPool(5, 17L, TimeUnit.SECONDS))
                .build();
    }


    @Bean
    public DiscountApi getDiscountApi(Retrofit adaptorDiscountRetrofit) {
        return adaptorDiscountRetrofit.create(DiscountApi.class);
    }

    @Bean
    public DisplayApi getDisplayApi(Retrofit orderRetrofit) {
        return orderRetrofit.create(DisplayApi.class);
    }

    @Bean
    public PartnerApi getPartnerApi(Retrofit orderRetrofit) {
        return orderRetrofit.create(PartnerApi.class);
    }

    @Bean
    public PaymentApi getPaymentApi(Retrofit orderRetrofit) {
        return orderRetrofit.create(PaymentApi.class);
    }

    @Bean
    public ProductApi getProductApi(Retrofit orderRetrofit) {
        return orderRetrofit.create(ProductApi.class);
    }

    @Bean
    public PointApi getPointApi(Retrofit orderRetrofit) {
        return orderRetrofit.create(PointApi.class);
    }

    @Bean
    public UserApi getUserApi(Retrofit orderRetrofit) {
        return orderRetrofit.create(UserApi.class);
    }

    @Bean
    public FriendRecommendApi getFriendRecommendApi(Retrofit orderRetrofit) {
        return orderRetrofit.create(FriendRecommendApi.class);
    }

    @Bean
    public SetCommonHeaderInterceptor adaptorSetCommonHeaderInterceptor(){
        return new SetCommonHeaderInterceptor();
    }
}
