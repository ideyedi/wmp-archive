package com.wemakeprice.order.builder.validator;

import com.wemakeprice.escrow.common.dto.review.ReviewValidResponse;
import com.wemakeprice.escrow.common.dto.review.ReviewValidResponseData;
import com.wemakeprice.escrow.common.dto.review.ReviewValidResponseError;
import org.assertj.core.util.Lists;

import java.util.List;

public class ReviewValidResponseBuilder {

    private ReviewValidResponseData data;
    private List<ReviewValidResponseError> errors;

    public ReviewValidResponse build() {
        ReviewValidResponse response = new ReviewValidResponse();
        response.setData(data);
        response.setErrors(errors);
        return response;
    }

    public ReviewValidResponseBuilder withData(ReviewValidResponseData reviewValidResponseData) {
        this.data = reviewValidResponseData;
        return this;
    }

    public ReviewValidResponseBuilder withError(ReviewValidResponseError... error) {
        this.errors = Lists.newArrayList(error);
        return this;
    }

    public static ReviewValidResponseBuilder aReviewValidResponseBuilder() {
        return new ReviewValidResponseBuilder();
    }
}