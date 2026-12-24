package com.wemakeprice.escrow.api.service.order.discount.paymentmethod;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WPayAffiliateCard {

    SHINHAN(Arrays.asList("W953", "W954"), "W130", "신한카드")
    , LOTTE(Collections.singletonList("W952"), "W190",  "롯데카드")
    , KOOKMIN(Collections.singletonList("W956"), "W010", "국민카드")
    ;

    private final List<String> wpayCardCodeList; // 위메프페이 제휴 카드코드
    private final String defaultCardCode; // 일반 카드코드
    private final String paymentMethodNm;

    private static final Map<String, WPayAffiliateCard> WPAY_AFFILIATE_CARD_MAP = new HashMap<>();
    static {
        for (WPayAffiliateCard card : values()) {
            for (String wpayCardCode : card.getWpayCardCodeList()) {
                WPAY_AFFILIATE_CARD_MAP.put(wpayCardCode, card);
            }
        }
    }

    public static boolean isWPayAffiliateCard(String cardCode) {
        return WPAY_AFFILIATE_CARD_MAP.get(cardCode) != null;
    }

    /**
     * 위메프페이 제휴 카드인 경우 카드사 기본 카드코드로 변경
     */
    public static String getDefaultCardCode(String cardCode) {
        WPayAffiliateCard affiliateCard = WPAY_AFFILIATE_CARD_MAP.get(cardCode);
        if (affiliateCard == null) {
            return cardCode;
        }

        return affiliateCard.getDefaultCardCode();
    }
}
