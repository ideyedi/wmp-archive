package com.wemakeprice.order.discount.paymentmethod;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.WPayAffiliateCard;
import org.junit.Test;

public class WpayAffiliateCardTest {

    @Test
    public void testIsWpayAffiliateCard() {
        String wpayLOCredit = "W952";
        String wpaySHCredit = "W953";
        String wpaySHCheck = "W954";
        String wpayKBCredit = "W956";

        String hanaCard = "W950";
        String lotteCard = "W190";
        String shinhanCard = "W130";
        String kookminCard = "W010";

        // 제휴카드
        assertTrue(WPayAffiliateCard.isWPayAffiliateCard(wpayLOCredit));
        assertTrue(WPayAffiliateCard.isWPayAffiliateCard(wpaySHCredit));
        assertTrue(WPayAffiliateCard.isWPayAffiliateCard(wpaySHCheck));
        assertTrue(WPayAffiliateCard.isWPayAffiliateCard(wpayKBCredit));

        // 비제휴카드
        assertFalse(WPayAffiliateCard.isWPayAffiliateCard(hanaCard));
        assertFalse(WPayAffiliateCard.isWPayAffiliateCard(lotteCard));
        assertFalse(WPayAffiliateCard.isWPayAffiliateCard(shinhanCard));
        assertFalse(WPayAffiliateCard.isWPayAffiliateCard(kookminCard));
    }

    @Test
    public void testGetDefaultCardCode() {
        String wpayLOCredit = "W952";
        String wpaySHCredit = "W953";
        String wpaySHCheck = "W954";
        String wpayKBCredit = "W956";

        String hanaCard = "W950";
        String lotteCard = "W190";
        String shinhanCard = "W130";
        String kookminCard = "W010";

        assertEquals(hanaCard, WPayAffiliateCard.getDefaultCardCode(hanaCard));
        assertEquals(lotteCard, WPayAffiliateCard.getDefaultCardCode(wpayLOCredit));
        assertEquals(shinhanCard, WPayAffiliateCard.getDefaultCardCode(wpaySHCredit));
        assertEquals(shinhanCard, WPayAffiliateCard.getDefaultCardCode(wpaySHCheck));
        assertEquals(kookminCard, WPayAffiliateCard.getDefaultCardCode(wpayKBCredit));
    }
}
