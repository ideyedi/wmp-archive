package com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.card;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AdditionalCardInstallmentMonth {

    private int over;
    private int[] months;

    private AdditionalCardInstallmentMonth(int over, int[] months) {
        this.over = over;
        this.months = months;
    }

    public static AdditionalCardInstallmentMonth of(int over, int[] months) {
        return new AdditionalCardInstallmentMonth(over, months);
    }
}

