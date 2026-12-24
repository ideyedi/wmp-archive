package com.wemakeprice.escrow.api.config.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.wemakeprice.escrow.api.service.api.ReviewApi;
import com.wemakeprice.escrow.common.dto.review.ReviewValidResponse;
import com.wemakeprice.escrow.support.configuration.RestClientConfiguration;
import com.wemakeprice.green.web.client.ResourceRouteConfigure;
import lombok.RequiredArgsConstructor;
import okhttp3.OkHttpClient;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.IOException;

@Import(RestClientConfiguration.class)
@RequiredArgsConstructor
@Configuration
public class ReviewApiConfig {

    private final ResourceRouteConfigure resourceRouteConfigure;

    @Bean
    public Retrofit reviewRetrofit(OkHttpClient shortClient) {
        Gson gson = new GsonBuilder()
            .setLenient()
            .create();

        return new Retrofit.Builder()
            .baseUrl(resourceRouteConfigure.getUrl("reviewApi"))
            .client(shortClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build();
    }

    @Bean
    public ReviewApi getReviewApi(@Qualifier("reviewRetrofit") Retrofit reviewRetrofit) {
        return reviewRetrofit.create(ReviewApi.class);
    }

    public static ReviewValidResponse execute(@NotNull Call<ReviewValidResponse> call) throws IOException {
        Response<ReviewValidResponse> response = call.execute();
        return ReviewValidResponse.toResponse(response);
    }
}
