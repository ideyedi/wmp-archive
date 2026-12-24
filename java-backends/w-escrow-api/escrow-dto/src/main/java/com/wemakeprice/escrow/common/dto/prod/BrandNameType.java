package com.wemakeprice.escrow.common.dto.prod;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BrandNameType {
    KOR("KOR"),
    ENG("ENG");

    private final String code;

    public static String getDisplayBrandName(String brandDispName, String brandNm, String brandNmEng) {
            if(KOR.getCode().equals(brandDispName))  return brandNm;
            if(ENG.getCode().equals(brandDispName))  return brandNmEng;
            return null;
    }
}
