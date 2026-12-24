package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Getter
@Setter
@NoArgsConstructor
public class AdditionalCardInstallmentMonth {
    private int over;
    private int[] months;

    @Builder
    public static AdditionalCardInstallmentMonth of(int over, int[] months) {
        AdditionalCardInstallmentMonth additionalCardInstallmentMonth = new AdditionalCardInstallmentMonth();
        additionalCardInstallmentMonth.setOver(over);
        additionalCardInstallmentMonth.setMonths(months);
        return additionalCardInstallmentMonth;
    }
}

