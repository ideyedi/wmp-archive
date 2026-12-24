package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.payment.AccountDto;
import com.wemakeprice.escrow.common.dto.payment.Refund;

public class RefundFixture {
    public static Refund point() {
        Refund refund = new Refund();
        refund.setRefundType("POINT");
        refund.setAccountDto(new AccountDto());
        return refund;
    }
}
