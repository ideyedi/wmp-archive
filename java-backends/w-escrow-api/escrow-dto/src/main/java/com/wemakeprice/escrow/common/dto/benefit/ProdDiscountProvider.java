package com.wemakeprice.escrow.common.dto.benefit;

import com.google.common.collect.Lists;
import lombok.Getter;

import java.util.List;

public enum ProdDiscountProvider {
    ADMIN("ADMIN", "어드민")
    , PARTNER("PARTNER", "파트너")
    ;

    @Getter
    private final String code;

    @Getter
    private final String name;

    ProdDiscountProvider(String code, String name){
        this.code= code;
        this.name= name;
    }

    private static final List<ProdDiscountProvider> PROVIDER_TYPES = Lists.newArrayList(ProdDiscountProvider.values());

    public static ProdDiscountProvider fromCode(String code) {
        return PROVIDER_TYPES.stream().filter(t -> t.code.equals(code)).findFirst().orElse(null);
    }


}