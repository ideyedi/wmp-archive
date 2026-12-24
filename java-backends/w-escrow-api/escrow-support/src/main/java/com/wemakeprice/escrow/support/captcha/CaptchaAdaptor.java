package com.wemakeprice.escrow.support.captcha;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.ResponseBody;
import org.springframework.stereotype.Component;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;

@Slf4j
@Component
@AllArgsConstructor
public class CaptchaAdaptor {

    public final RemoteCaptchaApi captchaApi;

    public String getId() throws IOException {
        Call<CaptchaResponse> call = captchaApi.getId();
        Response<CaptchaResponse> response = call.execute();
        if (response.raw().isSuccessful() && response.body() != null) {
            return response.body().getCaptchaId();
        }
        return "";
    }

    public byte[] getImage(String captchaId) throws IOException {
        Call<ResponseBody> call = captchaApi.getImage(captchaId);
        Response<ResponseBody> response = call.execute();
        if (response.raw().isSuccessful() && response.body() != null) {
            return response.body().bytes();
        } else {
            return new byte[]{};
        }
    }

    public byte[] getAudio(String captchaId) throws IOException {
        Call<ResponseBody> call = captchaApi.getAudio(captchaId);
        Response<ResponseBody> response = call.execute();
        if (response.raw().isSuccessful() && response.body() != null) {
            return response.body().bytes();
        } else {
            return new byte[]{};
        }
    }

    public boolean validation(CaptchaValidParam captchaValidParam) throws IOException {
        Call<CaptchaResponse> call = captchaApi.validation(captchaValidParam);
        Response<CaptchaResponse> response = call.execute();
        if (response.raw().isSuccessful() && response.body() != null) {
            return "SUCCESS".equalsIgnoreCase(response.body().getCaptchaResult());
        }
        return false;
    }
}
