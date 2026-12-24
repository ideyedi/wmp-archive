package com.wemakeprice.escrow.api.service.order.production.request.validator;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.api.ReviewApi;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.review.ReviewValidResponse;
import com.wemakeprice.escrow.common.dto.review.ReviewValidResponseData;
import com.wemakeprice.escrow.common.dto.review.ReviewValidResponseError;
import com.wemakeprice.order.builder.create.BundleBuilder;
import com.wemakeprice.order.builder.create.OrderOptBuilder;
import com.wemakeprice.order.builder.create.OrderProdBuilder;
import com.wemakeprice.order.builder.product.OptionBuilder;
import com.wemakeprice.order.builder.product.ProductBuilder;
import com.wemakeprice.order.builder.validator.ReviewValidResponseBuilder;
import com.wemakeprice.order.product.MallType;
import okhttp3.Request;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;


@RunWith(MockitoJUnitRunner.class)
public class ReviewValidatorTest {

    @InjectMocks
    private ReviewValidator reviewValidator;

    @Mock
    private ReviewApi reviewApi;

    @Before
    public void setup() {
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void 체험단_판매유형이_아닌경우() {
        OrderProd orderProd = OrderProdBuilder.anOrderProd().withProductNo(123455).build();
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest()
                .withBundles(BundleBuilder.aBundle().withOrderProd(orderProd))
                .withProducts(ProductBuilder.aProduct().withProductNo(orderProd.getProductNo()).withMallType(MallType.NORMAL)
                    .withOption(OptionBuilder.anOption().optionUse(false)).build())
                .build();

        assertThat(orderRequest.isNotExpProduct()).isTrue();
    }

    @Test
    public void 체험단_판매유형인_경우() {
        OrderRequest orderRequest = anOrderRequest();
        assertThat(orderRequest.isNotExpProduct()).isFalse();
    }

    @Test
    public void 유효성체크_정상() {
        ReviewValidResponseData data = new ReviewValidResponseData();
        data.setSuccess(true);

        Call<ReviewValidResponse> responseCall = getCallResponse(ReviewValidResponseBuilder.aReviewValidResponseBuilder().withData(data).build());
        given(reviewApi.checkValidation(any())).willReturn(responseCall);

        reviewValidator.validate(anOrderRequest());
        assertThat(data.isSuccess()).isTrue();
    }

    @Test
    public void 유효성체크_검증_오류_체험단이_아닙니다() {

        ReviewValidResponseError error = new ReviewValidResponseError();
        error.setCode(6116);
        error.setDetail("체험단이 아닙니다.");

        Call<ReviewValidResponse> responseCall = getCallResponse(ReviewValidResponseBuilder.aReviewValidResponseBuilder().withError(error).build());
        given(reviewApi.checkValidation(any())).willReturn(responseCall);

        assertThatThrownBy(() -> reviewValidator.validate(anOrderRequest()))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5253.getMessage());
    }

    @Test
    public void 유효성체크_검증_오류_이미_체험중인_상품이_있습니다() {

        ReviewValidResponseError error = new ReviewValidResponseError();
        error.setCode(6117);
        error.setDetail("이미 체험중인 상품이 있습니다.");

        Call<ReviewValidResponse> responseCall = getCallResponse(ReviewValidResponseBuilder.aReviewValidResponseBuilder().withError(error).build());
        given(reviewApi.checkValidation(any())).willReturn(responseCall);

        assertThatThrownBy(() -> reviewValidator.validate(anOrderRequest()))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5252.getMessage());
    }

    @Test
    public void 유효성체크_검증_오류_주문이_실패하였습니다() {

        ReviewValidResponseError error = new ReviewValidResponseError();
        error.setCode(99999);
        error.setDetail("시스템 오류");

        Call<ReviewValidResponse> responseCall = getCallResponse(ReviewValidResponseBuilder.aReviewValidResponseBuilder().withError(error).build());
        given(reviewApi.checkValidation(any())).willReturn(responseCall);

        assertThatThrownBy(() -> reviewValidator.validate(anOrderRequest()))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5254.getMessage());
    }

    @Test
    public void 유효성체크_검증_오류_Null() {
        Call<ReviewValidResponse> responseCall = getCallResponse(ReviewValidResponseBuilder.aReviewValidResponseBuilder().build());
        given(reviewApi.checkValidation(any())).willReturn(responseCall);

        assertThatThrownBy(() -> reviewValidator.validate(anOrderRequest()))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5254.getMessage());
    }

    private OrderRequest anOrderRequest() {

        OrderOptBuilder orderOpt = OrderOptBuilder.anOrderOpt().withOptNo(123455).withOptQty(1);
        OrderProd orderProd = OrderProdBuilder.anOrderProd().withProductNo(123455).withOrderOpt(orderOpt).build();
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest()
                .withBundles(BundleBuilder.aBundle().withOrderProd(orderProd))
                .withProducts(ProductBuilder.aProduct().withProductNo(orderProd.getProductNo()).withMallType(MallType.EXP).withOption(OptionBuilder.anOption().optionUse(false)).build())
                .build();

        orderRequest.getUser().setMid(123515L);

        return orderRequest;
    }

    private Call<ReviewValidResponse> getCallResponse(ReviewValidResponse reviewValidResponse) {
        return new Call<ReviewValidResponse>() {
            @Override
            public Response<ReviewValidResponse> execute() {
                return Response.success(reviewValidResponse);
            }
            @Override
            public void enqueue(Callback<ReviewValidResponse> callback) {}
            @Override
            public boolean isExecuted() {return false;}
            @Override
            public void cancel() {}
            @Override
            public boolean isCanceled() {return false;}
            @Override
            public Call<ReviewValidResponse> clone() {return null;}
            @Override
            public Request request() {return null;}
        };
    }
}
