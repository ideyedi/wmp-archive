package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import com.wemakeprice.green.web.client.header.UserAgentType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AutoDiscountRequest {
    private Long mid;
    private UserAgentType userAgentType;
    private Long affiliateChannelCd;

    public static AutoDiscountRequest create(Long mid, UserAgentType userAgentType, Long affiliateChannelCd) {
        AutoDiscountRequest autoDiscountRequest = new AutoDiscountRequest();
        autoDiscountRequest.setMid(mid);
        autoDiscountRequest.setUserAgentType(userAgentType);
        autoDiscountRequest.setAffiliateChannelCd(affiliateChannelCd);
        return autoDiscountRequest;
    }
}
