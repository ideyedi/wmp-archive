package com.wemakeprice.escrow.support.vertical.benefit;

import com.wemakeprice.escrow.support.coupon.RemoteBenefitValidRequest;
import com.wemakeprice.escrow.support.coupon.RemoteCouponUseRequest;
import com.wemakeprice.escrow.support.coupon.RemoteResponse;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface RemoteVBenefitApi {

    /* 주문서 쿠폰 사용 */
    @POST("/escrow/coupon/use")
    Call<Void> use(@Body RemoteCouponUseRequest request);

    /* 주문서 쿠폰 사용 취소 */
    @POST("/escrow/coupon/cancel")
    Call<Void> cancel(@Body RemoteCouponUseRequest request);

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
}
