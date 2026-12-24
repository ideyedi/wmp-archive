package com.wemakeprice.escrow.api.service.order.production.request.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.api.ReviewApi;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.review.ReviewValidRequest;
import com.wemakeprice.escrow.common.dto.review.ReviewValidResponse;
import com.wemakeprice.order.review.ReviewResponseCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.logstash.logback.marker.Markers;
import org.slf4j.Marker;
import org.springframework.stereotype.Component;
import retrofit2.Call;

import java.io.IOException;
import java.util.List;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.ORDER_CREATE_ERROR_5252;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.ORDER_CREATE_ERROR_5253;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.ORDER_CREATE_ERROR_5254;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewValidator {

    private final ReviewApi reviewApi;
    private static final Marker REVIEW_VALIDATION = Markers.append("logKey", "REVIEW_VALIDATION");

    public void validate(OrderRequest orderRequest) {
        if (orderRequest.isNotExpProduct()) {
            return;
        }

        this.checkValidation(orderRequest);
    }

    /**
     * 체험단 상품 유효성API 체크
     */
    void checkValidation(OrderRequest orderRequest) {
        this.prodCheck(orderRequest.getMid(), orderRequest.getOrderProds());
    }

    private void prodCheck(long mid, List<OrderProd> orderProdList) {
        orderProdList.forEach(orderProd ->
                optCheck(mid, orderProd.getProdNo(), orderProd.getOrderOpt())
        );
    }

    private void optCheck(long mid, long prodNo, List<OrderOpt> orderOptList) {
        orderOptList.forEach(orderOpt ->
                reviewValidation(ReviewValidRequest.create(mid, prodNo, orderOpt.getOptNo()))
        );
    }

    private void reviewValidation(ReviewValidRequest reviewValidRequest) {
        ReviewValidResponse reviewValidResponse;
        try {
            Call<ReviewValidResponse> call = reviewApi.checkValidation(reviewValidRequest);
            reviewValidResponse = ReviewValidResponse.toResponse(call.execute());
        } catch (IOException e) {
            log.error(REVIEW_VALIDATION, "> reviewApi error reviewValidRequest : {}", reviewValidRequest);
            throw InvalidRequestParameterException.create(ORDER_CREATE_ERROR_5254);
        }

        if (reviewValidResponse.getData() != null && reviewValidResponse.getData().isSuccess()) {
            log.info(REVIEW_VALIDATION, "> isSuccess : {}, reviewValidRequest : {}", reviewValidResponse.getData().isSuccess(), reviewValidRequest);
        } else {
            if (ReviewResponseCode.CODE_6117.isEquals(reviewValidResponse.getCode())) {
                log.info(REVIEW_VALIDATION, "> Response : {}, reviewValidRequest : {}", reviewValidResponse.getErrors(), reviewValidRequest);
                throw InvalidRequestParameterException.create(ORDER_CREATE_ERROR_5252);
            } else if (ReviewResponseCode.CODE_6116.isEquals(reviewValidResponse.getCode())) {
                log.info(REVIEW_VALIDATION, "> Response : {}, reviewValidRequest : {}", reviewValidResponse.getErrors(), reviewValidRequest);
                throw InvalidRequestParameterException.create(ORDER_CREATE_ERROR_5253);
            } else {
                log.warn(REVIEW_VALIDATION, "> Response : {}, reviewValidRequest : {}", reviewValidResponse.getErrors(), reviewValidRequest);
                throw InvalidRequestParameterException.create(ORDER_CREATE_ERROR_5254);
            }
        }
    }
}