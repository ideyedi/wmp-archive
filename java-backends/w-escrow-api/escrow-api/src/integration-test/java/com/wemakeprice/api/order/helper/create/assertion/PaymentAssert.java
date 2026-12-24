package com.wemakeprice.api.order.helper.create.assertion;

import com.wemakeprice.escrow.api.mapper.order.OrderMapper;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PgKind;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class PaymentAssert {

    @Autowired
    private OrderMapper orderMapper;

    public void isVBank(long paymentNo) {
        Payment savedPayment = orderMapper.selectPayment(paymentNo);

        assertThat(savedPayment.getPaymentStatus()).isEqualTo(PaymentStatus.F2);
        assertThat(savedPayment.getParentMethodCd()).isEqualTo(ParentMethodCd.VBANK);
        assertThat(savedPayment.getMethodCd()).isEqualTo("W005");
        assertThat(savedPayment.getAmount()).isGreaterThan(0);
        assertThat(savedPayment.getPgKind()).isNotNull();
        assertThat(savedPayment.getPgMid()).isNotBlank();
        assertThat(savedPayment.getPgTid()).isNotBlank();
        assertThat(savedPayment.getPgOid()).isNotBlank();
        assertThat(savedPayment.getPgOid()).isNotBlank();
        assertThat(savedPayment.getVbankNo()).isNotBlank();
        assertThat(savedPayment.getVbankDepositorNm()).isNotBlank();
        assertThat(savedPayment.getVbankRemitterNm()).isNotBlank();
        assertThat(savedPayment.getVbankExpireDt()).isNotBlank();
        assertThat(savedPayment.getRegDt()).isNotBlank();
        assertThat(savedPayment.getChgDt()).isNotBlank();
    }

    public void isFree(long paymentNo) {
        Payment savedPayment = orderMapper.selectPayment(paymentNo);
        assertThat(savedPayment.getPaymentStatus()).isEqualTo(PaymentStatus.F3);
        assertThat(savedPayment.getParentMethodCd()).isEqualTo(ParentMethodCd.FREE);
        assertThat(savedPayment.getMethodCd()).isEqualTo("FREE");
        assertThat(savedPayment.getPgKind()).isEqualTo(PgKind.NONE);
        assertThat(savedPayment.getAmount()).isEqualTo(0);

    }
}
