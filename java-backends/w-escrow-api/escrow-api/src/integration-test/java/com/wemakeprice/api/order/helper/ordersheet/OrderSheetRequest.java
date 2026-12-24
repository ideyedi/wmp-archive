package com.wemakeprice.api.order.helper.ordersheet;

import com.wemakeprice.api.order.helper.ProductBuilder;
import com.wemakeprice.api.order.helper.cart.TestCartResponse;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.green.web.client.header.UserAgentType;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang.StringUtils;

@Getter
@Builder
public class OrderSheetRequest {
    @Builder.Default
    private long mid = 1000000029; // user@example.com

    // select orderSheet
    @Builder.Default
    private String dealYn = "N";

    @Builder.Default
    private UserAgentType userAgentType = UserAgentType.PC;

    @Builder.Default
    private String appOsVersion = StringUtils.EMPTY;

    @Builder.Default
    private String appName = StringUtils.EMPTY;

    @Builder.Default
    private String selectionYn = "Y";

    private Long affiliateCd;

    @Builder.Default
    private String purchaseRequest = "PROD";

    // cart
    public Cart toCart(TestCartResponse cartResponse) {
        return Cart.create(
                cartResponse.getCartNo(),
                mid,
                cartResponse.getSessionId(),
                selectionYn, affiliateCd,
                purchaseRequest,
                cartResponse.getCartPathNo());
    }

    @Builder.Default
    private ProductBuilder requestItem = ProductBuilder.builder();

    public DealCartSave getCartRequest() {
        DealCartSave dealCartSave = new DealCartSave();
        dealCartSave.setSelectionYn(selectionYn);
        dealCartSave.setDealYn(dealYn);
        dealCartSave.setProdCartSave(requestItem.build());
        dealCartSave.setMid(mid);
        return dealCartSave;
    }

    public OrderSheetRequest withDealYn(String dealYn) {
        this.dealYn = dealYn;
        return this;
    }
}
