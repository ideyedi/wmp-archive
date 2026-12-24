package com.wemakeprice.order.adaptor.v1.ordersheet.payment.app;

import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@Builder
@ToString
public class AppInfo {

    private UserAgentType userAgentType;
    private UserDeviceOsType userDeviceOsType;
    private String userAgentStr;
    private Long channelId;
    private String appOsVersion;
    private String wmpAppName;
    private String appVersion;
    private int reviewAppKind;
}
