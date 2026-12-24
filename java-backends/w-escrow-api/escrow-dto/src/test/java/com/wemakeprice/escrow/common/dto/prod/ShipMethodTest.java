package com.wemakeprice.escrow.common.dto.prod;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ShipMethodTest {

    @Test
    public void testFrom() {
        assertThat(ShipMethod.from("OP")).isEqualTo(ShipMethod.OVERSEA_PARCEL);
        assertThat(ShipMethod.from("LT")).isEqualTo(ShipMethod.LOCAL_TICKET);
        assertThat(ShipMethod.from("O")).isNull();
        assertThat(ShipMethod.from(null)).isNull();
    }
}