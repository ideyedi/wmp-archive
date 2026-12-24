package com.wemakeprice.order.product;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;


public class ProductTypeTest {
    @Test
    public void testGetProductType() {
        assertThat(ProductType.from("E")).isEqualTo(ProductType.E_TICKET);
    }

    @Test
    public void testGetProductType_unknown() {
        assertThat(ProductType.from("X")).isEqualTo(ProductType.UNKNOWN);
    }
}