package com.wemakeprice.escrow.common.model;

import java.util.Arrays;
import lombok.Getter;

@Getter
public enum TicketValidPeriodType {

    /* 티켓 유효기간 */
    PERIOD,   // 기간
    DATE,     // 구매일
    NONE
    ;

    public static TicketValidPeriodType from(String period) {
        return Arrays.stream(values())
            .filter(value -> value.name().equals(period))
            .findFirst()
            .orElse(NONE);
    }
}
