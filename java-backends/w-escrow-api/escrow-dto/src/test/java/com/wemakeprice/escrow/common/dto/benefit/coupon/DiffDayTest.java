package com.wemakeprice.escrow.common.dto.benefit.coupon;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class DiffDayTest {

    @Test
    public void testGetValidDiffDay_time() {
        assertThat(DiffDay.INSTANCE.get(DiffDay.VALID_TYPE_TIME, "48")).isEqualTo("2");

        assertThat(DiffDay.INSTANCE.get(DiffDay.VALID_TYPE_TIME, "28")).isEqualTo("1");
    }

    @Test
    public void testGetValidDiffDay_time_empty() {
        assertThat(DiffDay.INSTANCE.get(DiffDay.VALID_TYPE_TIME, "")).isEmpty();
    }

    @Test
    public void testGetValidDiffDay_time_invalid_format() {
        assertThat(DiffDay.INSTANCE.get(DiffDay.VALID_TYPE_TIME, "a")).isEqualTo("a");
    }

    @Test
    public void testGetValidDiffDay_day() {
        assertThat(DiffDay.INSTANCE.get("DAY", "3")).isEqualTo("3");
    }
}