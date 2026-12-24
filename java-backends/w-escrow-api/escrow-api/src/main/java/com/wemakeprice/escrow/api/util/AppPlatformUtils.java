package com.wemakeprice.escrow.api.util;


import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.order.AppPlatform;
import com.wemakeprice.green.web.client.header.UserAgentType;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;

public class AppPlatformUtils {

    private AppPlatformUtils() {}

    public static AppPlatform getAppPlatform() {

        HttpServletRequest httpRequest = RequestUtils.getHttpServletRequest();
        String userAgentType = RequestUtils.getUserAgentType(httpRequest);
        String appVersion = RequestUtils.getAppVersion(httpRequest);
        String appName = RequestUtils.getAppName(httpRequest);

        return getAppPlatform(userAgentType, appVersion, appName);
    }

    public static AppPlatform getAppPlatform(String userAgentType, String appVersion, String appName) {

        if(UserAgentType.APP.name().equals(userAgentType) && StringUtils.isNotBlank(appVersion)){
            AppPlatform appPlatform= AppPlatform.APP_NAME_MAPS.get(appName);
            return appPlatform != null? appPlatform : AppPlatform.WMP;
        }

        return AppPlatform.NONAPP;
    }

    public static boolean isWStyleAppRequest() {
        return getAppPlatform().isWStyleAppRequest();
    }

    public static Cart.CartType decideCartType(String branchId){
        return getAppPlatform().decideCartType(branchId);
    }

    /**
     *
     * @param version 기준 버전
     * @param anotherVersion 비교 대상 버전
     * @return 0: 동일, -1 version 이 anotherVersion 보다 작음, 1: version이 anotherVersion 보다 큼.
     */
    public static int compareVersion(String version, String anotherVersion) {
        if (StringUtils.isEmpty(version)) {
            throw new IllegalArgumentException("'version' parameter should be not null and empty value.");
        }

        if (StringUtils.isEmpty(anotherVersion)) {
            throw new IllegalArgumentException("'anotherVersion' parameter should be not null and empty value.");
        }

        String[] splitVersion = version.split("\\.");
        String[] splitAnotherVersion = anotherVersion.split("\\.");
        int length = Math.min(splitVersion.length, splitAnotherVersion.length);
        for (int i = 0; i < length; i++) {
            int nVersion = Integer.parseInt(splitVersion[i]);
            int nAnotherVersion = Integer.parseInt(splitAnotherVersion[i]);
            int result;
            if ((result = Integer.compare(nVersion, nAnotherVersion)) != 0) {
                return result;
            }
        }
        return Integer.compare(splitVersion.length, splitAnotherVersion.length);
    }

}
