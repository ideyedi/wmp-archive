package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.green.web.client.header.UserDeviceType;

public class UserDeviceInfoFixture {
    public static UserDeviceInfo MacOnPc() {
        return new UserDeviceInfo(UserDeviceType.PC, UserDeviceOsType.MAC_OS_X);
    }
}
