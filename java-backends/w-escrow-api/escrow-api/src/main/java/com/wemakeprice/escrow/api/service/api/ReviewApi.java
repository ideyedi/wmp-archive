package com.wemakeprice.escrow.api.service.api;

import com.wemakeprice.escrow.common.dto.review.ReviewValidRequest;
import com.wemakeprice.escrow.common.dto.review.ReviewValidResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ReviewApi {

    /**
     * 체험단 주문시 검증API
     */
    @POST("/experienceGroup/order/checkValidation")
    Call<ReviewValidResponse> checkValidation(@Body ReviewValidRequest reviewValidRequest);
}
