package com.wemakeprice.escrow.common.util;

import org.junit.Test;

import static org.assertj.core.api.Java6Assertions.assertThat;

public class EscrowStringUtilsTest {

    @Test
    public void testDroppingMessage_over() {
        String message = "aklda";

        String result = EscrowStringUtils.droppingMessage(message, 2);
        assertThat(result).isEqualTo("ak");
    }

    @Test
    public void testDroppingMessage_under() {
        String message = "aklda";

        String result = EscrowStringUtils.droppingMessage(message, 19);
        assertThat(result).isEqualTo(message);
    }

    @Test
    public void testDroppingMessage_null() {

        String result = EscrowStringUtils.droppingMessage(null, 19);
        assertThat(result).isNull();
    }
}