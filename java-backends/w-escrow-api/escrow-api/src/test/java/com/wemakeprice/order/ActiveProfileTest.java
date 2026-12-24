package com.wemakeprice.order;

import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Java6Assertions.assertThat;

public class ActiveProfileTest {

    @Test
    public void testIsProduction() {
        ActiveProfile activeProfile = new ActiveProfile();
        ReflectionTestUtils.setField(activeProfile, "activeProfile", "prod");

        assertThat(activeProfile.isProduction()).isTrue();
    }

    @Test
    public void testIsProduction_dev() {
        ActiveProfile activeProfile = new ActiveProfile();
        ReflectionTestUtils.setField(activeProfile, "activeProfile", "dev");

        assertThat(activeProfile.isProduction()).isFalse();
    }
}