package com.wemakeprice.api.order.helper.create;

import com.wemakeprice.escrow.api.service.order.OrderProcessingService;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrderReturn;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class TestOrderCreateHelper {
    @Autowired
    private OrderProcessingService orderProcessingService;

    public PaymentOrderReturn order(TestOrderRequest testOrderRequest) throws Exception {
        long mid = testOrderRequest.getMid();

        PaymentOrderReturn result = orderProcessingService.create(testOrderRequest.toPaymentOrder(), mid);

        assertThat(mid).isEqualTo(result.getMid());

        assertThat(result.getReceiveCd()).isNotBlank();
        assertThat(result.getPaymentStatus()).isNotNull();
        assertThat(result.getBuyerNm()).isNotBlank();
        assertThat(result.getSessionId()).isNotBlank();

        assertThat(result.getUserStatus()).isNotBlank();
        return result;
    }
}
