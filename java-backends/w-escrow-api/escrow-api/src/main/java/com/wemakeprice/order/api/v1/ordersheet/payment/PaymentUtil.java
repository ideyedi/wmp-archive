package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.service.user.UserHelper;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.UserClassifyType;
import com.wemakeprice.order.util.UserAgentTypeUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PaymentUtil {

    public static boolean includeWonder(UserAgentType userAgentType, long mid, UserClassifyType userClassifyType) {
        return UserAgentTypeUtil.isMWebOrApp(userAgentType) && UserHelper.isMember(mid) && userClassifyType == UserClassifyType.NORMAL;
    }
}
