package com.wemakeprice.escrow.support.captcha;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface RemoteCaptchaApi {
    @GET("/login/getCaptchaId")
    Call<CaptchaResponse> getId();

    @GET("/login/getCaptchaImage")
    Call<ResponseBody> getImage(@Query("captchaId") String captchaId);

    @GET("/login/getCaptchaAudio")
    Call<ResponseBody> getAudio(@Query("captchaId") String captchaId);

    @POST("/login/checkValidCaptchaStr")
    Call<CaptchaResponse> validation(@Body CaptchaValidParam captchaValidParam);
}