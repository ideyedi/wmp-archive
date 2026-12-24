package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;


import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

public interface WPayApi {

    /**
     * 위메프페이 주문서용 통합 API
     * http://internal.example.com/pages/viewpage.action?pageId=159103352
     *
     * @param mid
     * @return WPayOrderSheetResponse
     */
    @Deprecated
    @GET("/v2/order/tokens")
    Call<WPayOrderSheetResponse> findTokens(@Header("X-User-Id") long mid, @Header("X-Api-Key") String key, @Query("svcId") String svcId);


    /**
     * 위메프페이 주문서용 결제수단 정책 API
     * http://internal.example.com/pages/viewpage.action?pageId=167057794
     *
     * @return WPayOrderSheetResponse
     */
    @Deprecated
    @GET("/v2/order/policy")
    Call<WPayOrderSheetPolicyResponse> findPolicy(@Header("X-Api-Key") String key);


    /**
     * 위메프페이 주문서용 통합 API
     * http://internal.example.com/pages/viewpage.action?pageId=159103352
     *
     * @param mid
     * @return WPayOrderSheetResponse
     */
    @GET("/v3/order/tokens")
    Call<WPayOrderSheetResponse> findTokensV3(@Header("X-User-Id") long mid, @Header("X-Api-Key") String key, @Query("svcId") String svcId);


    /**
     * 위메프페이 주문서용 결제수단 정책 API
     * http://internal.example.com/pages/viewpage.action?pageId=167057794
     *
     * @return WPayOrderSheetResponse
     */
    @GET("/v3/order/policy")
    Call<WPayOrderSheetPolicyResponse> findPolicyV3(@Header("X-Api-Key") String key);
}
