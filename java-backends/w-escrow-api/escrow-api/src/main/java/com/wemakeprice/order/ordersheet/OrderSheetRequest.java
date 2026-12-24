package com.wemakeprice.order.ordersheet;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.green.web.client.header.UserAgentType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderSheetRequest {
    private Cart cart;
    private UserAgentType userAgentType;
    private String appOsVersion;
    private String appName;
    private String directChannelId;

    public String getUserAgentName() {
        return userAgentType.name();
    }
}
