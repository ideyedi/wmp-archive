package com.wemakeprice;

import com.wemakeprice.green.web.client.header.WmpAppName;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class HttpRequestHelper {
    public static void createWeMakePriceAppRequest(){
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(WmpHeaderKey.WMP_APP_NAME, WmpAppName.WE_MAKE_PRICE);
        request.addHeader(WmpHeaderKey.MOBILE_APP_VERSION, "5.21");
        request.addHeader(HttpHeaders.USER_AGENT," Dalvik/2.1.0 (Linux; U; Android 9; SM-G950N Build/PPR1.180610.011) WeMakePrice Android App/5.21.0");
        request.addHeader(WmpHeaderKey.USER_AGENT_TYPE, "APP");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    public static void createWStyleAppRequest(){
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(WmpHeaderKey.WMP_APP_NAME, WmpAppName.W_Style);
        request.addHeader(WmpHeaderKey.MOBILE_APP_VERSION, "5.21");
        request.addHeader(HttpHeaders.USER_AGENT," Dalvik/2.1.0 (Linux; U; Android 9; SM-G950N Build/PPR1.180610.011) WStyle Android App/5.21.0");
        request.addHeader(WmpHeaderKey.USER_AGENT_TYPE, "APP");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    public static void createWFreshAppRequest(){
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(WmpHeaderKey.WMP_APP_NAME, WmpAppName.W_Fresh);
        request.addHeader(WmpHeaderKey.MOBILE_APP_VERSION, "5.21");
        request.addHeader(HttpHeaders.USER_AGENT," Dalvik/2.1.0 (Linux; U; Android 9; SM-G950N Build/PPR1.180610.011) WFresh Android App/5.21.0");
        request.addHeader(WmpHeaderKey.USER_AGENT_TYPE, "APP");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }
}
