package com.wemakeprice.order.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MallType {

    /* 판매유형 */
    NORMAL("NOR"),    // 일반
    BIZ("BIZ"),    // 비즈물
    NPU("NPU"),    // 첫구매 전용상품
    RP1("RP1"),    // 재구매 30일 전용상품
    RP2("RP2"),    // 재구매 60일 전용상품
    RP3("RP3"),    // 재구매 90일 전용상품
    RP4("RP4"),    // 재구매 180일 전용상품
    RP5("RP5"),    // 재구매 365일 전용상품
    RP6("RP6"),    // 재구매 7일 전용상품
    RP7("RP7"),    // 재구매 14일 전용상품
    RP8("RP8"),    // 재구매 21일 전용상품
    ICP("ICP"),    // 본인인증 상품
    EXP("EXP");    // 체험단 상품

    private final String code;

    public boolean isType(String code) {
        return this.code.equals(code);
    }

    public static boolean isRPUOnly(String code) {
        return RP1.getCode().equals(code)
            || RP2.getCode().equals(code)
            || RP3.getCode().equals(code)
            || RP4.getCode().equals(code)
            || RP5.getCode().equals(code)
            || RP6.getCode().equals(code)
            || RP7.getCode().equals(code)
            || RP8.getCode().equals(code);
    }
}
