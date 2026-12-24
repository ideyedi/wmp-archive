package com.wemakeprice.api.order.helper.ordersheet;

import com.wemakeprice.api.order.helper.cart.TestCartHelper;
import com.wemakeprice.api.order.helper.cart.TestCartResponse;
import com.wemakeprice.escrow.api.service.order.OrderSheetService;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class TestOrderSheetHelper {
    @Autowired
    private OrderSheetService orderSheetService;

    @Autowired
    private TestCartHelper cart;

    public CartResponse directOrder(OrderSheetRequest orderSheetRequest) throws Exception {
        TestCartResponse cartResponse = cart.directBuy(orderSheetRequest);

        CartResponse orderSheet = orderSheetService.selectOrderSheet(
                orderSheetRequest.toCart(cartResponse),
                orderSheetRequest.getUserAgentType(),
                orderSheetRequest.getAppOsVersion(),
                orderSheetRequest.getAppName()
        );

        assertThat(orderSheet.getCartPathNo()).isEqualTo(cartResponse.getCartPathNo());

        assertThat(orderSheet.getUser().getMid()).isEqualTo(cartResponse.getMid());
        return orderSheet;
    }
}
