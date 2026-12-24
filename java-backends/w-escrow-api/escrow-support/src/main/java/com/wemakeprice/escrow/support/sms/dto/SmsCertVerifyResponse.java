package com.wemakeprice.escrow.support.sms.dto;


import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class SmsCertVerifyResponse {
    @Getter
    @Setter
    private Data data;

    @Getter
    @Setter
    private List<ResponseError> errors;

    @Setter
    @Getter
    public static class Data {
        private String smsCertToken;
    }

    @Setter
    @Getter
    public class ResponseError {
        private String status;
        private String code;
        private String title;
        private String detail;
    }

    public String getSmsCertToken() {
        return data.getSmsCertToken();
    }

    public static SmsCertVerifyResponse create(String smsCertToken) {
        SmsCertVerifyResponse response = new SmsCertVerifyResponse();
        response.setData(new Data());
        response.getData().setSmsCertToken(smsCertToken);
        return response;
    }

    public String getMessage() {
        return this.errors.stream().findFirst()
                .map(SmsCertVerifyResponse.ResponseError::getDetail)
                .orElse("");
    }
}
