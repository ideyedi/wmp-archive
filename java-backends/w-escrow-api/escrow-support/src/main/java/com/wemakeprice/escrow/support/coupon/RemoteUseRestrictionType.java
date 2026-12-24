package com.wemakeprice.escrow.support.coupon;

import com.wemakeprice.escrow.support.dto.CodeEnum;
import lombok.Getter;

public enum RemoteUseRestrictionType implements CodeEnum {
    //발급대상 (제한없음: NL, 첫구매: NB, 기간 내 비구매: RB, 직접방문: DV, EP쿠폰: EP)
    NO_LIMIT("NL", "제한없음"),
    NB("NB", "첫구매"),
    RB("RB", "기간 내 비구매"),
    DV("DV", "직접방문"),
    EP("EP", "EP쿠폰"),
    FR("FR", "위메프페이 첫등록"),
    MG("MG", "회원등급"),
    WP("WP", "스토어 찜");

    @Getter
    private final String code;
    @Getter
    private final String description;

    RemoteUseRestrictionType(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
