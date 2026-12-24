package com.wemakeprice.order.api.v1.ordersheet.payment.app;

import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.api.util.RequestUtils;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.app.AppInfo;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class AppInfoCreator {

    public AppInfo of(UserAgentType userAgentType, String userAgentStr, String appOsVersion, String affiliateHeaderStr, HttpServletRequest httpRequest) {
        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(userAgentStr);
        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        Long channelId = affiliateHeader == null ? null : affiliateHeader.getChannelId();
        String wmpAppName = OrderUtils.getWmpAppName(httpRequest);
        String appVersion = RequestUtils.getAppVersion(httpRequest);
        int reviewAppKind = AppPlatformUtils.getAppPlatform().getDecideReviewAppKind();

        return AppInfo.builder()
            .userAgentType(userAgentType)
            .userDeviceOsType(userDeviceInfo.getUserDeviceOsType())
            .userAgentStr(userAgentStr)
            .appOsVersion(appOsVersion)
            .channelId(channelId)
            .wmpAppName(wmpAppName)
            .appVersion(appVersion)
            .reviewAppKind(reviewAppKind)
            .build();
    }
}