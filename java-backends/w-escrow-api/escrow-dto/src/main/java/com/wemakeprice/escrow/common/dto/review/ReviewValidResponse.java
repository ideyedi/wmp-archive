package com.wemakeprice.escrow.common.dto.review;

import com.google.gson.Gson;
import com.wemakeprice.order.review.ReviewResponseCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.util.ObjectUtils;
import retrofit2.Response;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Getter
@Setter
@ToString
public class ReviewValidResponse {
    private ReviewValidResponseData data;
    private List<ReviewValidResponseError> errors;

    public static ReviewValidResponse toResponse(@NotNull Response<ReviewValidResponse> response) {
        if (response.isSuccessful()) {
            if (ObjectUtils.isEmpty(response.body())) {
                throw new IllegalStateException("ReviewValidResponse body is empty");
            } else {
                return response.body();
            }
        } else if (400 == response.code()) {
            if (ObjectUtils.isEmpty(response.errorBody())) {
                throw new IllegalStateException("ReviewValidResponse error body is empty");
            } else {
                return new Gson().fromJson(response.errorBody().charStream(), ReviewValidResponse.class);
            }
        }
        throw new IllegalStateException("ReviewValidResponse toResponse is error");
    }

    public int getCode() {
        return Optional.ofNullable(errors).orElse(Collections.emptyList())
                .stream().findFirst()
                .map(ReviewValidResponseError::getCode)
                .orElse(ReviewResponseCode.CODE_99999.getCode());
    }
}
