package com.wemakeprice.escrow.domain.order.create;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.service.order.OrderPolicyService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.builder.create.PaymentBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.dto.admin.PgKind.INICIS;
import static com.wemakeprice.order.builder.create.PaymentOrderBuilder.aPaymentOrder;
import static org.assertj.core.api.Java6Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class VBankDivisionPolicyServiceTest {
    @InjectMocks
    private VBankDivisionPolicyService service;

    @Mock
    private OrderPolicyService orderPolicyService;

    @Test
    public void testValidate_mobile_vbank() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withUserAgent(UserAgentType.MWEB)
                .withPayment(PaymentBuilder.aPayment().parentMethodCd(ParentMethodCd.VBANK).methodCd("W005"))
                .build();

        HttpRequestHelper.createWeMakePriceAppRequest();
        OrderRequest orderRequest = OrderRequestBuilder.anOrderRequest().build();
        orderRequest.setPaymentOrder(paymentOrder);
        service.setVBankPgDivisionPolicy(orderRequest);

        assertThat(paymentOrder.getPayment().getPgKind()).isEqualTo(INICIS);
        assertThat(paymentOrder.getPayment().getPgMid()).isEqualTo(INICIS.getPgName());
    }

}