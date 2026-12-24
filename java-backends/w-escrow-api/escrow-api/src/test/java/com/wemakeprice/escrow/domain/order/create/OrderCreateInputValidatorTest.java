package com.wemakeprice.escrow.domain.order.create;

import com.wemakeprice.escrow.api.mapper.order.OrderMapper;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PgKind;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.pg.PgMobileSetAuth;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.ActiveProfile;
import com.wemakeprice.order.builder.create.PaymentBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.dto.admin.PgKind.INICIS;
import static com.wemakeprice.order.builder.create.PaymentOrderBuilder.aPaymentOrder;
import static org.assertj.core.api.Java6Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class OrderCreateInputValidatorTest {
    @InjectMocks
    private OrderCreateInputValidator validator;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private ActiveProfile activeProfile;

    @Test
    public void testValidate_PC_PHONE() {

        PaymentOrder paymentOrder = aPaymentOrder()
                .withUserAgent(UserAgentType.PC)
                .withPayment(PaymentBuilder.aPayment().parentMethodCd(ParentMethodCd.PHONE))
                .build();
        validator.validationPaymentOrder(paymentOrder);
    }

    @Test
    public void testValidate_mobile_phone_null_pgMoblieSetAuth() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withUserAgent(UserAgentType.MWEB)
                .withPayment(PaymentBuilder.aPayment().parentMethodCd(ParentMethodCd.PHONE))
                .build();

        assertThatThrownBy(() -> validator.validationPaymentOrder(paymentOrder))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5114.getMessage());
    }

    @Test
    public void testValidate_mobile_phone_empty_pgKind() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withUserAgent(UserAgentType.MWEB)
                .withPgMobileSetAuth(new PgMobileSetAuth())
                .withPayment(PaymentBuilder.aPayment().parentMethodCd(ParentMethodCd.PHONE))
                .build();

        assertThatThrownBy(() -> validator.validationPaymentOrder(paymentOrder))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5114.getMessage());
    }

    @Test
    public void testValidate_production_not_equals_pgKind() {
        PgMobileSetAuth pgMobileSetAuth = new PgMobileSetAuth();
        pgMobileSetAuth.setPgKind(INICIS);
        pgMobileSetAuth.setPgMid("mid");
        PaymentOrder paymentOrder = aPaymentOrder()
                .withUserAgent(UserAgentType.MWEB)
                .withPgMobileSetAuth(pgMobileSetAuth)
                .withPayment(PaymentBuilder.aPayment().parentMethodCd(ParentMethodCd.PHONE))
                .build();

        paymentOrder.getPayment().setPgKind(PgKind.KICC);

        given(activeProfile.isProduction()).willReturn(true);

        assertThatThrownBy(() -> validator.validationPaymentOrder(paymentOrder))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5114.getMessage());
    }

    @Test
    public void testValidate_production_not_equals_pgMid() {
        PgMobileSetAuth pgMobileSetAuth = new PgMobileSetAuth();
        pgMobileSetAuth.setPgKind(INICIS);
        pgMobileSetAuth.setPgMid("mid");
        PaymentOrder paymentOrder = aPaymentOrder()
                .withUserAgent(UserAgentType.MWEB)
                .withPgMobileSetAuth(pgMobileSetAuth)
                .withPayment(PaymentBuilder.aPayment().parentMethodCd(ParentMethodCd.PHONE))
                .build();

        paymentOrder.getPayment().setPgKind(INICIS);
        paymentOrder.getPayment().setPgMid("2mid");

        given(activeProfile.isProduction()).willReturn(true);

        assertThatThrownBy(() -> validator.validationPaymentOrder(paymentOrder))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5114.getMessage());
    }

    @Test
    public void testValidate_mobile_empty_payment_null_pgMobileSetAuth() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withUserAgent(UserAgentType.MWEB)
                .build();
        paymentOrder.setPayment(null);

        assertThatThrownBy(() -> validator.validationPaymentOrder(paymentOrder))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5108.getMessage());
    }

    @Test
    public void testValidate_mobile_empty_payment_empty_pgOid() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withUserAgent(UserAgentType.MWEB)
                .withPgMobileSetAuth(new PgMobileSetAuth())
                .build();
        paymentOrder.setPayment(null);

        assertThatThrownBy(() -> validator.validationPaymentOrder(paymentOrder))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5108.getMessage());
    }

    @Test
    public void testValidate_mobile_empty_payment_already_ordered() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withUserAgent(UserAgentType.MWEB)
                .withPgMobileSetAuth(new PgMobileSetAuth())
                .build();
        paymentOrder.setPayment(null);
        paymentOrder.getPgMobileSetAuth().setPgOid("pgOid");

        Payment ordered = new Payment();
        ordered.setPaymentStatus(PaymentStatus.F3);
        given(orderMapper.selectPaymentByOid("pgOid")).willReturn(ordered);

        assertThatThrownBy(() -> validator.validationPaymentOrder(paymentOrder))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5109.getMessage());
    }

    @Test
    public void testValidate_mobile_empty_payment_already_ordered_F1() {
        PaymentOrder paymentOrder = aPaymentOrder()
                .withUserAgent(UserAgentType.MWEB)
                .withPgMobileSetAuth(new PgMobileSetAuth())
                .build();
        paymentOrder.setPayment(null);
        paymentOrder.getPgMobileSetAuth().setPgOid("pgOid");

        Payment ordered = new Payment();
        ordered.setPaymentStatus(PaymentStatus.F1);
        given(orderMapper.selectPaymentByOid("pgOid")).willReturn(ordered);

        assertThatThrownBy(() -> validator.validationPaymentOrder(paymentOrder))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5108.getMessage());
    }
}
