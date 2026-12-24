package com.wemakeprice.order.adaptor.v1.ordersheet.payment.advantage;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
public class PaymentAdvantage {

    @Schema(description = "플랫폼(PC,MOBILE)")
    private final String platform;

    @Schema(description = "결제수단")
    private final String parentMethodCd;

    @Schema(description = "상세결제수단")
    private final String methodCd;

    @Schema(description = "상세결제수단명")
    private final String methodNm;

    @Schema(description = "혜택메세지1")
    private final String message1;

    @Schema(description = "혜택메세지2")
    private final String message2;

    @Schema(description = "혜택메세지3")
    private final String message3;

    @Schema(description = "노출이미지")
    private final String imgUrlMobile;

    @Builder
    public PaymentAdvantage(String platform, String parentMethodCd, String methodCd, String methodNm,
        String message1, String message2, String message3, String imgUrlMobile) {
        this.platform = platform;
        this.parentMethodCd = parentMethodCd;
        this.methodCd = methodCd;
        this.methodNm = methodNm;
        this.message1 = message1;
        this.message2 = message2;
        this.message3 = message3;
        this.imgUrlMobile = imgUrlMobile;
    }
}



