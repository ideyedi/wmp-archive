package com.wemakeprice.escrow.common.dto.payment;

import com.wemakeprice.green.web.client.header.UserAgentType;
import org.junit.Test;

import static org.assertj.core.api.Java6Assertions.assertThat;

public class PlatformTest {

    @Test
    public void getName() {
        assertThat(Platform.PC.name()).isEqualTo("PC");
        assertThat(Platform.MOBILE.name()).isEqualTo("MOBILE");
        assertThat(Platform.MAPP.name()).isEqualTo("MAPP");
    }

    @Test
    public void findByAgentType() {
        assertThat(Platform.findByUserAgentType(UserAgentType.PC.name())).isEqualTo("PC");
        assertThat(Platform.findByUserAgentType(UserAgentType.MWEB.name())).isEqualTo("MOBILE");
        assertThat(Platform.findByUserAgentType(UserAgentType.APP.name())).isEqualTo("MOBILE");
    }
}