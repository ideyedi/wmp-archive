package com.wemakeprice.escrow.api.util;

import com.wemakeprice.escrow.common.dto.order.AppPlatform;
import com.wemakeprice.green.web.client.header.WmpAppName;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Set;

public class RequestUtils {

    private RequestUtils(){}

    public static HttpServletRequest getHttpServletRequest() {
        return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    }

    public static String getAppName(HttpServletRequest httpRequest){
        String userAgent = httpRequest.getHeader(HttpHeaders.USER_AGENT); //장바구니, ResourceClient
        String wmpUserAgent = httpRequest.getHeader(WmpHeaderKey.USER_AGENT);//주문서, Retrofit, Adaptor

        Set<String> appNames = AppPlatform.APP_NAME_MAPS.keySet();
        for(String appName : appNames){
            if((userAgent != null && userAgent.contains(appName))
                    || (wmpUserAgent != null && wmpUserAgent.contains(appName))) {
                return appName;
            }
        }

        return WmpAppName.WE_MAKE_PRICE;
    }


    public static String getAppVersion(HttpServletRequest httpRequest){
        return httpRequest.getHeader(WmpHeaderKey.MOBILE_APP_VERSION);
    }

    public static String getUserAgentType(HttpServletRequest httpRequest){
        return httpRequest.getHeader(WmpHeaderKey.USER_AGENT_TYPE);
    }
}
