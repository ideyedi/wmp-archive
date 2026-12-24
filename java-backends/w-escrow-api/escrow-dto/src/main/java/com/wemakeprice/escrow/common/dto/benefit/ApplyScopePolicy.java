package com.wemakeprice.escrow.common.dto.benefit;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum ApplyScopePolicy {
    ALL("ALL", "전체"),
    PROD("PROD", "상품"),
    DEAL("DEAL", "딜"),
    PROMO("PROMO", "기획전"),
    SELLER("SELLER", "판매자"),
    CATE("CATE", "카테고리"),
    BRAND("BRAND", "브랜드");

    private String code;
    private String name;

    private static final Map<String, ApplyScopePolicy> CODE_MAPS = Arrays.stream(ApplyScopePolicy.values())
            .collect(Collectors.toMap(ApplyScopePolicy::getCode, Function.identity()));

    public static ApplyScopePolicy of(String applyScopeCode) {
        return CODE_MAPS.get(applyScopeCode);
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    ApplyScopePolicy(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
