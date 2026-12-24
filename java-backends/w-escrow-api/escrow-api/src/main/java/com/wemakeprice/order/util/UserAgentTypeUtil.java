package com.wemakeprice.order.util;

import com.wemakeprice.green.web.client.header.UserAgentType;

public class UserAgentTypeUtil {
    public static boolean isMWebOrApp(UserAgentType userAgentType) {
        return UserAgentType.MWEB.equals(userAgentType) || UserAgentType.APP.equals(userAgentType);
    }
}
