package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.payment.PaymentUser;

public class PaymentUserFixture {
    public static PaymentUser basic() {
        PaymentUser paymentUser = new PaymentUser();
        paymentUser.setPurchaseName("김민구");
        paymentUser.setPurchaseEmail("user@example.com");
        paymentUser.setPurchaseEmail("01027849663");
        return paymentUser;
    }
}
