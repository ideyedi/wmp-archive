package com.wemakeprice.escrow.common.dto.realtime.wmp;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class WmpPartnerPrice {

    private final String partnerId; // 파트너 ID
    private final WmpPartnerProductPriceInfo productPriceInfo; // 상품정보

    public static WmpPartnerPrice create(String partnerId, WmpPartnerProductPriceInfo productPriceInfo) {
        return new WmpPartnerPrice(partnerId, productPriceInfo);
    }
}
