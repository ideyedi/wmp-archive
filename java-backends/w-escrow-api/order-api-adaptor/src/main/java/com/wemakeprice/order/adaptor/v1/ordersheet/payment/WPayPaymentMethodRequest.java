package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.UserClassifyType;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class WPayPaymentMethodRequest {
    private long mid;
    private UserClassifyType userClassifyType;
    private UserAgentType userAgentType;
    private UserDeviceOsType userDeviceOsType;
    private String userDeviceOsMajorVersion;
    private String appOsVersion;
    private String wmpAppName;
    private int reviewAppKind;
}
