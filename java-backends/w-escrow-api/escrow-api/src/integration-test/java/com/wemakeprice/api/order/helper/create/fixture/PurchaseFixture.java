package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.api.order.helper.create.TestOrderSheetHelper;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.user.User;

import java.util.Optional;

public class PurchaseFixture {
    private PurchaseFixture() {
    }

    public static Purchase from(CartResponse orderSheet) {
        Purchase purchase = new Purchase();
        purchase.setTotProdPrice(orderSheet.getTotalPrice());
        purchase.setTotShipPrice(orderSheet.getTotalShipPrice());
        purchase.setTotProdDiscount(orderSheet.getTotalSalePriceDiscount());
        purchase.setTotPaymentPrice(TestOrderSheetHelper.calculatePayAmount(orderSheet));
        purchase.setPgPaymentPrice(TestOrderSheetHelper.calculatePayAmount(orderSheet));

        String userStatus = Optional.of(orderSheet)
                .map(CartResponse::getUser)
                .map(User::getUserStatus)
                .map(s -> Integer.toString(s))
                .orElse("N");

        purchase.setNonmemberOrderYn(userStatus);
        purchase.setSenderNm("테스트");
        return purchase;
    }
}
