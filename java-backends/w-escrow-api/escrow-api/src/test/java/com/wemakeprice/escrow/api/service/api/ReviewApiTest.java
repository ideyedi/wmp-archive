package com.wemakeprice.escrow.api.service.api;

import com.wemakeprice.escrow.api.config.api.ReviewApiConfig;
import com.wemakeprice.escrow.common.dto.review.ReviewValidRequest;
import com.wemakeprice.escrow.common.dto.review.ReviewValidResponse;
import com.wemakeprice.green.web.client.ResourceRouteConfigure;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.IfProfileValue;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import retrofit2.Call;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ReviewApi.class})
@Import({ReviewApiConfig.class, ResourceRouteConfigure.class})
@EnableAutoConfiguration
@ActiveProfiles(profiles = {"local"})
@IfProfileValue(name = "spring.profiles.active", values = {"dev", "local", "test"})
@Slf4j
public class ReviewApiTest {

    @Autowired
    private ReviewApi ReviewApi;

    @Test
    public void testReviewApi() throws Exception {
        Call<ReviewValidResponse> result = ReviewApi.checkValidation(ReviewValidRequest.create(1234, 1324564, 624523));
        ReviewValidResponse response = ReviewValidResponse.toResponse(result.execute());

        assertThat(response.getErrors().get(0).getCode()).isEqualTo("6116");
        assertThat(response.getErrors().get(0).getDetail()).isEqualTo("체험단이 아닙니다.");
    }
}