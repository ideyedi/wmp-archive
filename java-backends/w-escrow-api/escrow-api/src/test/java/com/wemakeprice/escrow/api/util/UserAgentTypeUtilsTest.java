package com.wemakeprice.escrow.api.util;

import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.WmpAppName;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class UserAgentTypeUtilsTest {
    @Test
    public void testIsMobileWeb() {
        //given
        UserAgentType userAgentType = UserAgentType.MWEB;
        String appName = "";

        //when
        boolean result = UserAgentTypeUtils.isMobileWebOrWeMakePriceApp(userAgentType, appName);

        //then
        assertThat(result).isTrue();
    }

    @Test
    public void testIsWeMakePriceApp() {
        //given
        UserAgentType userAgentType = UserAgentType.APP;
        String appName = WmpAppName.WE_MAKE_PRICE;

        //when
        boolean result = UserAgentTypeUtils.isMobileWebOrWeMakePriceApp(userAgentType, appName);

        //then
        assertThat(result).isTrue();
    }

    @Test
    public void testIsMobileWebOrWeMakePriceAppWhenApp() {
        //given
        UserAgentType userAgentType = UserAgentType.APP;
        String appName = WmpAppName.WE_MAKE_PRICE;

        //when
        boolean result = UserAgentTypeUtils.isMobileWebOrWeMakePriceApp(userAgentType, appName);

        //then
        assertThat(result).isTrue();
    }

    @Test
    public void testIsMobileWebOrWeMakePriceAppWhenMobileWeb() {
        //given
        UserAgentType userAgentType = UserAgentType.MWEB;
        String appName = "";

        //when
        boolean result = UserAgentTypeUtils.isMobileWebOrWeMakePriceApp(userAgentType, appName);

        //then
        assertThat(result).isTrue();
    }
}