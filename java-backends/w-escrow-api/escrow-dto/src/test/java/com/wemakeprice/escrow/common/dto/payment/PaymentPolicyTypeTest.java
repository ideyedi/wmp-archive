package com.wemakeprice.escrow.common.dto.payment;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public class PaymentPolicyTypeTest {

    @Test
    public void PaymentPolicyTypeTest() {
        // given
        PaymentPolicyType normal = PaymentPolicyType.NORMAL;
        PaymentPolicyType gift_card = PaymentPolicyType.GIFT_CARD;
        PaymentPolicyType gold = PaymentPolicyType.GOLD;
        PaymentPolicyType culture = PaymentPolicyType.CULTURE;
        PaymentPolicyType promotion = PaymentPolicyType.PROMOTION;

        // then
        assertThat(normal.code).isEqualTo("0");
        assertThat(normal.description).isEqualTo("일반");
        assertThat(gift_card.code).isEqualTo("1");
        assertThat(gift_card.description).isEqualTo("상품권");
        assertThat(gold.code).isEqualTo("2");
        assertThat(gold.description).isEqualTo("순금");
        assertThat(culture.code).isEqualTo("3");
        assertThat(culture.description).isEqualTo("문화비소득공제");
        assertThat(promotion.code).isEqualTo("4");
        assertThat(promotion.description).isEqualTo("프로모션");
    }
}