package com.wemakeprice.escrow.common.dto.common;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AffiliateIdTest {

    @Test
    public void AffiliateIdCheck() {
        // given, when, then
        assertThat(AffiliateId.WMP0000008.getId().equals("wmp0000008")).isTrue();
    }
}