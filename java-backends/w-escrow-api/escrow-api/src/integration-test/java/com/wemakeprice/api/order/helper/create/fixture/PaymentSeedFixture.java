package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.api.order.helper.create.TestOrderSheetHelper;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;

public class PaymentSeedFixture {
    private PaymentSeedFixture() {
    }

    public static PaymentSeed from(CartResponse orderSheet) {
        PaymentSeed paymentSeed = new PaymentSeed();
        paymentSeed.setPgAmount(TestOrderSheetHelper.calculatePayAmount(orderSheet));
        return paymentSeed;
    }
}
