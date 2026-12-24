package com.wemakeprice.escrow.common.dto.response;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class EscrowApiResultTest {

    @Test
    public void testParseMessage() {
        assertThat(EscrowApiResult.PROD_VALIDATION_50048.getMessage(new String[]{"10"}))
                .isEqualTo("최대 10개 까지만 구매가능한 상품입니다.");
    }

    @Test
    public void testParseMessage_2_agrs() {
        assertThat(EscrowApiResult.PROD_VALIDATION_50015.getMessage(new String[]{"1", "10"}))
                .isEqualTo("1일동안 최대 10개까지만 구매가능한 상품 입니다.");
    }

    @Test
    public void testParseMessage_3_agrs() {
        assertThat(EscrowApiResult.PROD_VALIDATION_50024.getMessage(new String[]{"1", "10", "test"}))
                .isEqualTo("1일동안 최대 10개까지만 구매가능한 상품 입니다.\ntest");
    }

    @Test
    public void testParseMessage_2_agrs_1_missiong() {
        assertThat(EscrowApiResult.PROD_VALIDATION_50015.getMessage(new String[]{"1"}))
                .isEqualTo("1일동안 최대 {1}개까지만 구매가능한 상품 입니다.");
    }
}