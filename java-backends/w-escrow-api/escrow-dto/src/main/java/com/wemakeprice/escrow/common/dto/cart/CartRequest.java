package com.wemakeprice.escrow.common.dto.cart;

import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.green.web.client.header.UserDeviceType;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Delegate;

@Getter
@Setter
public class CartRequest {
    @Delegate
    private Cart cart = new Cart();

    String agentType;
    UserDeviceInfo userDeviceInfo;
    SearchType searchType;

    public UserDeviceInfo getUserDeviceInfo() {
        return userDeviceInfo == null ? new UserDeviceInfo(UserDeviceType.UNKNOWN, UserDeviceOsType.UNKNOWN) : userDeviceInfo;
    }

    public static CartRequest create(long mid, String agentType, SearchType searchType) {
        CartRequest cartRequest = new CartRequest();
        cartRequest.setMid(mid);
        cartRequest.setAgentType(agentType);
        cartRequest.setSearchType(searchType);
        return cartRequest;
    }

    public static CartRequest create(long mid, Long affiliateCd, String agentType, String selectionYn, SearchType searchType) {
        CartRequest cartRequest = new CartRequest();
        cartRequest.setMid(mid);
        cartRequest.setSelectionYn(selectionYn);
        cartRequest.setAffiliateCd(affiliateCd);
        cartRequest.setAgentType(agentType);
        cartRequest.setSearchType(searchType);
        return cartRequest;
    }

    public static CartRequest create(long cartNo, long mid, String sessionId, String selectionYn,
                                     Long affiliateCd, String agentType, UserDeviceInfo userDeviceInfo, Cart.CartType cartType, SearchType searchType) {
        CartRequest cartRequest = new CartRequest();
        cartRequest.setCartNo(cartNo);
        cartRequest.setMid(mid);
        cartRequest.setSessionId(sessionId);
        cartRequest.setSelectionYn(selectionYn);
        cartRequest.setAffiliateCd(affiliateCd);
        cartRequest.setAgentType(agentType);
        cartRequest.setUserDeviceInfo(userDeviceInfo);
        cartRequest.setCartType(cartType);
        cartRequest.setSearchType(searchType);
        return cartRequest;
    }
}
