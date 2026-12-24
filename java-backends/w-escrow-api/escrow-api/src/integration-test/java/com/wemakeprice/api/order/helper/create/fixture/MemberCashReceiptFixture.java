package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;

public class MemberCashReceiptFixture {
    public static MemberCashReceipt none() {
        MemberCashReceipt memberCashReceipt = new MemberCashReceipt();
        memberCashReceipt.setCashReceiptStatus("N");
        return memberCashReceipt;
    }
}
