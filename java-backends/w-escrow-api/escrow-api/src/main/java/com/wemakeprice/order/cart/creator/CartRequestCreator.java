package com.wemakeprice.order.cart.creator;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.Cart.CartType;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.SearchType;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CartRequestCreator {

    public static CartRequest of(Cart cart, String selectionYn, String agentType, String userAgent, CartType cartType, SearchType searchType) {
        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(userAgent);

        CartRequest cartRequest = new CartRequest();
        cartRequest.setCartNo(cart.getCartNo());
        cartRequest.setMid(cart.getMid());
        cartRequest.setSessionId(cart.getSessionId());
        cartRequest.setSelectionYn(selectionYn);
        cartRequest.setAgentType(agentType);
        cartRequest.setUserDeviceInfo(userDeviceInfo);
        cartRequest.setCartType(cartType);
        cartRequest.setSearchType(searchType);
        return cartRequest;
    }
}
