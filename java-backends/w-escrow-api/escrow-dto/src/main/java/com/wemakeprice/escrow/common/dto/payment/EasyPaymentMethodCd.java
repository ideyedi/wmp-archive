package com.wemakeprice.escrow.common.dto.payment;

import lombok.Getter;

import java.util.Arrays;

/**
 * Created on 2019. 7. 9
 * 간편결제 상세결제수단코드
 */
public enum EasyPaymentMethodCd {
    WDPY("WDPY"),   //위메프페이
    WSPY("WSPY"),   //삼성페이
    WPNW("WPNW"),   //페이나우
    WPKO("WPKO"),   //페이코
    WKAO("WKAO"),   //카카오페이
/*    NPAY("NPAY"),   //네이버페이*/
    ;

    @Getter
    private String code;

    EasyPaymentMethodCd(String code) {
        this.code = code;
    }

    /**
     * 입력받은 코드가 간편결제 상세결제수단 코드인지 확인합니다.
     * @param code
     * @return
     */
    public static boolean findByCode(String code) {
        return Arrays.stream(EasyPaymentMethodCd.values())
                .anyMatch(p -> p.getCode().equals(code));
    }

    public static boolean isWonderPay(String methodCd) {
        return EasyPaymentMethodCd.WDPY.getCode().equals(methodCd);
    }
}
