package com.wemakeprice.escrow.api.util;

import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.WmpAppName;

public class UserAgentTypeUtils {
    private UserAgentTypeUtils() {
    }

    public static boolean isMobileWebOrWeMakePriceApp(UserAgentType userAgentType, String appName) {
        return isMobileWeb(userAgentType) || isWeMakePriceApp(userAgentType, appName);
    }

    public static boolean isMobileWeb(UserAgentType userAgentType) {
        return UserAgentType.MWEB.equals(userAgentType);
    }

    public static boolean isWeMakePriceApp(UserAgentType userAgentType, String appName) {
        return UserAgentType.APP.equals(userAgentType) && WmpAppName.WE_MAKE_PRICE.equals(appName);
    }
}
