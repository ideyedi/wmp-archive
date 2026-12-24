package com.wemakeprice.escrow.api.util;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AppPlatformUtilsTest {

    @Test(expected = IllegalArgumentException.class)
    public void testCompareVersionException() {
        //when
        AppPlatformUtils.compareVersion("", "");
    }

    @Test
    public void testCompareVersion() {
        //when
        int actual2 = AppPlatformUtils.compareVersion("12.3", "12.3.4");
        int actual3 = AppPlatformUtils.compareVersion("12.3.4", "12.3");
        int actual4 = AppPlatformUtils.compareVersion("12.3.4", "12.3.5");
        int actual5 = AppPlatformUtils.compareVersion("12.3.5", "12.3.5");

        //then
        assertThat(actual2).isEqualTo(-1);
        assertThat(actual3).isEqualTo(1);
        assertThat(actual4).isEqualTo(-1);
        assertThat(actual5).isZero();
    }
}