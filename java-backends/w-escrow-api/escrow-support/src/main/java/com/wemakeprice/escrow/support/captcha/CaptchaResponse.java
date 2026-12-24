package com.wemakeprice.escrow.support.captcha;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CaptchaResponse {

    private Data data;

    @Getter
    @Setter
    public static class Data {
        private String captchaId;
        private String captchaResult;
    }

    public String getCaptchaId() {
        return data.captchaId;
    }

    public String getCaptchaResult() {
        return data.captchaResult;
    }
}
