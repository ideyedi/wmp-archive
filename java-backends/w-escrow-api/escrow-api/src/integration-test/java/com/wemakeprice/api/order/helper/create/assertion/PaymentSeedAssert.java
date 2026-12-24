package com.wemakeprice.api.order.helper.create.assertion;

import com.wemakeprice.escrow.api.mapper.order.OrderMapper;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class PaymentSeedAssert {
    @Autowired
    private OrderMapper orderMapper;

    public void isVBank(long paymentNo) {
        PaymentSeed savedPaymentSeed = orderMapper.selectPaymentSeed(paymentNo);

        assertThat(savedPaymentSeed.getPaymentStatus()).isEqualTo(PaymentStatus.F2);
        assertThat(savedPaymentSeed.getTotAmount()).isGreaterThan(0);
        assertThat(savedPaymentSeed.getPgAmount()).isGreaterThan(0);
        assertThat(savedPaymentSeed.getTotAmount()).isEqualTo(savedPaymentSeed.getPgAmount());
        assertThat(savedPaymentSeed.getPaidPointAmount()).isEqualTo(0);
        assertThat(savedPaymentSeed.getCancelPointAmount()).isEqualTo(0);
        assertThat(savedPaymentSeed.getFreePointAmount()).isEqualTo(0);
        assertThat(savedPaymentSeed.getPointAmount()).isEqualTo(0);
        assertThat(savedPaymentSeed.getRegDt()).isNotBlank();
        assertThat(savedPaymentSeed.getChgDt()).isNotBlank();
    }

    public void isFree(long paymentNo) {
        PaymentSeed savedPaymentSeed = orderMapper.selectPaymentSeed(paymentNo);
        assertThat(savedPaymentSeed.getPaymentStatus()).isEqualTo(PaymentStatus.F3);
        assertThat(savedPaymentSeed.getTotAmount()).isEqualTo(0);
        assertThat(savedPaymentSeed.getPaidPointAmount()).isEqualTo(0);
        assertThat(savedPaymentSeed.getPgAmount()).isEqualTo(0);
        assertThat(savedPaymentSeed.getCancelPointAmount()).isEqualTo(0);
        assertThat(savedPaymentSeed.getFreePointAmount()).isEqualTo(0);
    }
}
