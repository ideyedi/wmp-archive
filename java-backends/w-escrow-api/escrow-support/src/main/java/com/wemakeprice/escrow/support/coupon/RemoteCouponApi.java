package com.wemakeprice.escrow.support.coupon;

import com.wemakeprice.escrow.support.discount.RemoteCardDiscount;
import com.wemakeprice.escrow.support.discount.RemoteDiscount;
import com.wemakeprice.escrow.support.dto.PurchaseResponse;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * document
 * http://internal.example.com/swagger-ui.html#!/coupon-escrow-controller/getCouponIssueUsingPOST
 */
public interface RemoteCouponApi {

    /* 주문서 쿠폰 사용 */
    @POST("/escrow/coupon/use")
    Call<Void> use(@Body RemoteCouponUseRequest request);

    /* 주문서 쿠폰 사용 취소 */
    @POST("/escrow/coupon/cancel")
    Call<Void> cancel(@Body RemoteCouponUseRequest request);


    /**
     * 조회
     **/
    /* 쿠폰 발급 정보 조회 */
    @POST("/escrow/coupon/issueInfo")
    Call<RemoteResponse<List<RemoteCoupon>>> get(@Body List<RemoteCouponRequest> couponRequests);

    /* 상품/배송비 쿠폰 정보 조회 */
    @POST("/escrow/coupon/infoForOrder")
    Call<RemoteResponse<Map<String, List<RemoteCoupon>>>> getProdCoupon(@Body RemoteBenefitRequest request);

    /* 장바구니 쿠폰 정보 조회 */
    @POST("/escrow/coupon/cartInfoForOrder")
    Call<RemoteResponse<Map<String, RemoteCoupon>>> getCartCoupon(@Body RemoteBenefitRequest request);


    /**
     * 검증
     **/
    /* 상품 쿠폰 유효성 체크 */
    @POST("/escrow/coupon/prodCheckForOrder")
    Call<RemoteResponse<Map<Long, String>>> validateProdCoupon(@Body RemoteBenefitValidRequest request);

    /* 배송비 쿠폰 유효성 체크 */
    @POST("/escrow/coupon/shipCheckForOrder")
    Call<RemoteResponse<Map<Long, String>>> validateShipCoupon(@Body RemoteBenefitValidRequest request);

    /* 장바구니 쿠폰 유효성 체크 */
    @POST("/escrow/coupon/cartCheckForOrder")
    Call<RemoteResponse<Map<Long, String>>> validateCartCoupon(@Body RemoteBenefitValidRequest request);

    /* MID 기준 구매일자 유효성 체크 */
    @POST("/escrow/coupon/userBuyDateCheck")
    Call<RemoteResponse<PurchaseResponse>> validateUserBuyDate(@Query("mid") long mid, @Query("nonPurchasePeriod") int nonPurchasePeriod);


    /**
     * 할인
     **/
    /* 주문 할인 정보 조회 */
    @POST("/api/v1/discount/infoForOrder")
    Call<RemoteResponse<Map<String, RemoteDiscount>>> getProdDiscount(@Body RemoteBenefitRequest request);

    /* 카드사 할인 정보 조회 */
    @POST("/api/v1/discount/cardInfoForOrder")
    Call<RemoteResponse<RemoteCardDiscount>> getCardDiscount(@Body RemoteBenefitRequest request);

    /* 상품/배송비/제휴 즉시할인 유효성 체크 */
    @POST("/api/v1/discount/checkForOrder")
    Call<RemoteResponse<Map<Integer, String>>> validProdDiscount(@Body RemoteBenefitValidRequest request);

    /* 카드사 할인 유효성 체크 */
    @POST("/api/v1/discount/cardCheckForOrder")
    Call<RemoteResponse<Map<Integer, Object>>> validCardDiscount(@Body RemoteBenefitValidRequest request);

    /* 할인 정보 조회 */
    @GET("/api/v1/discount/infoCheckForOrder")
    Call<RemoteResponse<RemoteDiscount>> getDiscount(@Query("discountNo") long discountNo);
}
