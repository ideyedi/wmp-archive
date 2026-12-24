package com.wemakeprice.order.adaptor.v1.ordersheet.payment.refund;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
public class RefundBankCode {

    @Schema(description = "위메프내에서 사용하는 은행코드 같음")
    private final String wBankCode;

    @Schema(title = "은행명")
    private final String bankName;

    @Schema(title = "우선순위")
    private final int priority;

    @Schema(description = "기존에 사용되던 2자리 은행코드")
    private final String oldBankCode;

    @Schema(description = "자본시장통합법으로 2009년 4월 부터 적용되는 3자리 은행코드")
    private final String bankCode;

    @Builder
    private RefundBankCode(String wBankCode, String bankName, int priority, String oldBankCode, String bankCode) {
        this.wBankCode = wBankCode;
        this.bankName = bankName;
        this.priority = priority;
        this.oldBankCode = oldBankCode;
        this.bankCode = bankCode;
    }
}
