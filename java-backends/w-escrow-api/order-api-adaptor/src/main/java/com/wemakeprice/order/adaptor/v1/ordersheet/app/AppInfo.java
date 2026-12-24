package com.wemakeprice.order.adaptor.v1.ordersheet.app;

import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

@Getter
@ToString
@NoArgsConstructor
public class AppInfo {
    private String wmpAppName;
    private String appOsVersion;
    private UserDeviceOsType userDeviceOsType;
    private UserAgentType userAgentType;
    private Long channelId;
    private int reviewAppKind;

    @Builder
    public AppInfo(String wmpAppName, String appOsVersion, UserDeviceOsType userDeviceOsType, UserAgentType userAgentType, Long affiliateCd, int reviewAppKind) {
        this.wmpAppName = wmpAppName;
        this.appOsVersion = appOsVersion;
        this.userDeviceOsType = userDeviceOsType;
        this.userAgentType = userAgentType;
        this.channelId = affiliateCd;
        this.reviewAppKind = reviewAppKind;
    }

    /**
     * App 관련 정보 set
     */
    public static AppInfo from(String appName, Long affiliateCd, String appOsVersion, UserAgentType userAgentType) {
        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(userAgentType.name());
        boolean isIos = (userDeviceInfo.getUserDeviceOsType() == UserDeviceOsType.IOS);
        return AppInfo.builder()
                .appOsVersion(StringUtils.isBlank(appOsVersion) ? "" : appOsVersion)
                .wmpAppName(appName)
                .userDeviceOsType(isIos ? UserDeviceOsType.IOS : null)
                .userAgentType(userAgentType)
                .affiliateCd(affiliateCd)
                .build();
    }
}
