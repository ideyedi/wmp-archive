package com.wemakeprice.api.order.helper.create.fixture;

import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PgKind;
import com.wemakeprice.escrow.common.dto.payment.Payment;

public class PaymentFixture {
    private PaymentFixture() {
    }

    /**
     * 0결제
     */
    public static Payment free() {
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.FREE);
        payment.setMethodCd(ParentMethodCd.FREE.name());
        payment.setPgKind(PgKind.NONE);
        payment.setCashReceiptNo("001");
        payment.setCashReceiptUsage("RP");
        payment.setCashReceiptType("M");
        return payment;
    }

    /**
     * 무통장입금, 우리은행
     */
    public static Payment vBank() {
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.VBANK);
        payment.setMethodCd("W005");
        payment.setCashReceiptNo("01027849663");
        payment.setCashReceiptUsage("RP");
        payment.setCashReceiptType("M");
        return payment;
    }

    /**
     * 신용카드
     */
    public static Payment card() {
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.CARD);
        payment.setMethodCd("W210");
        payment.setCardQuota(1);
        payment.setCardInterestYn("Y");
        return payment;
    }

    public static Payment phone() {
        Payment payment = new Payment();
        payment.setParentMethodCd(ParentMethodCd.PHONE);
        payment.setMethodCd("WKTF");
        return payment;
    }
}
