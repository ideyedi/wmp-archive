package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.common.dto.common.MngCode;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.RefundBankCodeResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.Function;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Slf4j
@Component
public class RefundBankCodeResponseConverter implements Function<MngCode, RefundBankCodeResponse> {
    @Override
    public RefundBankCodeResponse apply(MngCode mngCode) {
        return RefundBankCodeResponse.builder()
                .wBankCode(mngCode.getMcCd())
                .bankName(mngCode.getMcNm())
                .priority(mngCode.getPriority())
                .oldBankCode(mngCode.getRef1())
                .bankCode(mngCode.getRef2())
                .build();
    }
}
