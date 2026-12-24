package com.wemakeprice.api.order.helper.create;

import com.wemakeprice.escrow.common.dto.cart.CartResponse;

public class TestOrderSheetHelper {
    public static long calculatePayAmount(CartResponse orderSheet) {
        return orderSheet.getTotalPrice() + orderSheet.getTotalShipPrice() - orderSheet.getTotalSalePriceDiscount();
    }
}
