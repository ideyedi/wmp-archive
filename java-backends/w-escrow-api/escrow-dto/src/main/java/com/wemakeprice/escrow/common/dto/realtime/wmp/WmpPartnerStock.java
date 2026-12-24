package com.wemakeprice.escrow.common.dto.realtime.wmp;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class WmpPartnerStock {

    private final String partnerId; // 파트너 ID
    private final WmpPartnerStockProductInfo productInfo; // 상품정보

    public static WmpPartnerStock create(String partnerId, WmpPartnerStockProductInfo productInfo) {
        return new WmpPartnerStock(partnerId, productInfo);
    }
}
