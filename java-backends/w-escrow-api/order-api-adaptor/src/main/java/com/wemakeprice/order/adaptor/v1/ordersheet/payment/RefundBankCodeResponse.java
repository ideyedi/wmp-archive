package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Setter
@Getter
@Builder
public class RefundBankCodeResponse {

    @Schema(description = "위메프내에서 사용하는 은행코드 같음")
    private String wBankCode;

    @Schema(title = "은행명")
    private String bankName;

    @Schema(title = "우선순위")
    private int priority;

    @Schema(description = "기존에 사용되던 2자리 은행코드")
    private String oldBankCode;

    @Schema(description = "자본시장통합법으로 2009년 4월 부터 적용되는 3자리 은행코드")
    private String bankCode;
}
