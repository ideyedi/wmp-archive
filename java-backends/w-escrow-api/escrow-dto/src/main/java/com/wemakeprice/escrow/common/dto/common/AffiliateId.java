package com.wemakeprice.escrow.common.dto.common;

import lombok.Getter;

@Getter
public enum AffiliateId {
    WMP0000008("wmp0000008") // 특정카드사 중 제휴채널로 유입 후 쿠폰발행목적이 카드 인 경우 제한 pgMid
    ;

    private String id;

    AffiliateId(String id) {
        this.id = id;
    }
}