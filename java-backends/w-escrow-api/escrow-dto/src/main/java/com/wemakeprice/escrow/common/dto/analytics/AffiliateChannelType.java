package com.wemakeprice.escrow.common.dto.analytics;

import lombok.Getter;

@Getter
public enum AffiliateChannelType {

    ADISON("adison")
    ;

    private final String code;

    AffiliateChannelType(String code) {
        this.code = code;
    }
}
