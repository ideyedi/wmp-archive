package com.wemakeprice.escrow.support.address;

import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.green.web.client.header.UserDeviceType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@ToString
public class SearchAddressRequest {
    private int index;
    private int pageSize;
    private String query;
    private UserDeviceInfo userDeviceInfo;

    public String getPlatform() {
        UserDeviceType userDeviceType = userDeviceInfo.getUserDeviceType();
        UserDeviceOsType userDeviceOsType = userDeviceInfo.getUserDeviceOsType();
        if (userDeviceType == UserDeviceType.APP) {
            if (userDeviceOsType == UserDeviceOsType.IOS) {
                return "iphone";
            } else if (userDeviceOsType == UserDeviceOsType.ANDROID) {
                return "android";
            }
        } else if (userDeviceType == UserDeviceType.PC) {
            return "pc";
        } else if (userDeviceType == UserDeviceType.MWEB) {
            return "mweb";
        }
        return "";
    }
}

