package com.wemakeprice.order.product;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TransTypeTest {

    @Test
    public void testFrom() {

        assertThat(TransType.from("D")).isEqualTo(TransType.DIRECT);
        assertThat(TransType.from("A")).isEqualTo(TransType.CONSIGNMENT);
    }
}