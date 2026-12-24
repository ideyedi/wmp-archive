package com.wemakeprice.escrow.api.util;

import com.wemakeprice.green.web.client.header.WmpAppName;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import org.junit.Test;
import org.springframework.http.HttpHeaders;

import javax.servlet.http.HttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class RequestUtilsTest {

    @Test
    public void getAppNameByHttpHeaders() {
        //given
        HttpServletRequest httpRequest = mock(HttpServletRequest.class);
        String userAgent = "Dalvik/2.1.0 (Linux; U; Android 9; SM-G950N Build/PPR1.180610.011) WStyle Android App/5.21.0";
        given(httpRequest.getHeader(HttpHeaders.USER_AGENT)).willReturn(userAgent);

        //when
        String actual = RequestUtils.getAppName(httpRequest);

        //then
        assertThat(actual).isEqualTo(WmpAppName.W_Style);
    }

    @Test
    public void getAppNameByWmpHeaderKey() {
        //given
        HttpServletRequest httpRequest = mock(HttpServletRequest.class);
        String wmpUserAgent = "Dalvik/2.1.0 (Linux; U; Android 9; SM-G950N Build/PPR1.180610.011) WStyle Android App/5.21.0";
        given(httpRequest.getHeader(WmpHeaderKey.USER_AGENT)).willReturn(wmpUserAgent);

        //when
        String actual = RequestUtils.getAppName(httpRequest);

        //then
        assertThat(actual).isEqualTo(WmpAppName.W_Style);
    }

    @Test
    public void testGetAppVersion() {
        //given
        HttpServletRequest httpRequest = mock(HttpServletRequest.class);
        String appVersion = "5.21.0";
        given(httpRequest.getHeader(WmpHeaderKey.MOBILE_APP_VERSION)).willReturn(appVersion);

        //when
        String actual = RequestUtils.getAppVersion(httpRequest);

        //then
        assertThat(actual).isEqualTo(appVersion);
    }


    @Test
    public void testGetUserAgentType() {
        //given
        HttpServletRequest httpRequest = mock(HttpServletRequest.class);
        given(httpRequest.getHeader(WmpHeaderKey.USER_AGENT_TYPE)).willReturn("APP");

        //when
        String actual = RequestUtils.getUserAgentType(httpRequest);

        //then
        assertThat(actual).isEqualTo("APP");
    }
}