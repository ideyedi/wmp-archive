package com.wemakeprice.escrow.common.dto.payment;

import lombok.Getter;

import java.util.Arrays;

/**
 * Created on 2019. 2. 1
 * 해외카드 상세결제수단코드
 */
public enum GlobalCard {
    W920("W920"),           //해외JCB카드
    W930("W930"),           //해외비자카드
    W940("W940")           //해외마스터카드
    ;

    @Getter
    private String code;

    GlobalCard(String code){
        this.code = code;
    }

    /**
     * 입력받은 코드가 해외카드 코드인지 확인합니다.
     * @param code
     * @return
     */
    public static  boolean findByCode(String code) {
        return Arrays.stream(GlobalCard.values())
                .anyMatch(p -> p.getCode().equals(code));
    }
}