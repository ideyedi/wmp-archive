package com.wemakeprice.escrow.domain.order.create.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.common.dto.admin.PgKind;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.dto.user.User;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.ORDER_CREATE_ERROR_5130;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.ORDER_CREATE_ERROR_5216;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@RunWith(MockitoJUnitRunner.class)
public class PaymentPolicyValidatorTest {

    @InjectMocks
    PaymentPolicyValidator paymentPolicyValidator;

    @Test
    public void paymentPolicyUser_notMatching_Name_Test() {
        // given
        ShippingAddress shippingAddress = new ShippingAddress();
        shippingAddress.setPhone("01022223333");
        shippingAddress.setReceiverName("홍길동");

        User user = new User();
        user.setMobile("010-2222-3333");
        user.setUserName("홍길금");

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setShippingAddress(shippingAddress);
        paymentOrder.setUser(user);

        // when, then
        assertThatThrownBy(() -> paymentPolicyValidator.checkShippingAddress(paymentOrder)).isInstanceOf(
            InvalidRequestParameterException.class).hasMessage(ORDER_CREATE_ERROR_5130.getMessage());
    }

    @Test
    public void paymentPolicyUser_notMatching_phone_Test() {
        // given
        ShippingAddress shippingAddress = new ShippingAddress();
        shippingAddress.setPhone("01022223333");
        shippingAddress.setReceiverName("홍길동");

        User user = new User();
        user.setMobile("010-1111-2222");
        user.setUserName("홍길동");

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setShippingAddress(shippingAddress);
        paymentOrder.setUser(user);

        // when, then
        assertThatThrownBy(() -> paymentPolicyValidator.checkShippingAddress(paymentOrder)).isInstanceOf(
            InvalidRequestParameterException.class).hasMessage(ORDER_CREATE_ERROR_5130.getMessage());
    }

    @Test
    public void paymentPolicyUser_notMatching_both_Test() {
        // given
        ShippingAddress shippingAddress = new ShippingAddress();
        shippingAddress.setPhone("01022223333");
        shippingAddress.setReceiverName("홍길동");

        User user = new User();
        user.setMobile("010-1111-2222");
        user.setUserName("홍길금");

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setShippingAddress(shippingAddress);
        paymentOrder.setUser(user);

        // when, then
        assertThatThrownBy(() -> paymentPolicyValidator.checkShippingAddress(paymentOrder)).isInstanceOf(
            InvalidRequestParameterException.class).hasMessage(ORDER_CREATE_ERROR_5130.getMessage());
    }

    @Test
    public void checkPgKind_WDPY_NOT_WONDER_TEST() {
        // given
        Payment payment = new Payment();
        payment.setMethodCd("WDPY");
        payment.setPgKind(PgKind.INICIS);

        // when, then
        assertThatThrownBy(() -> paymentPolicyValidator.checkPgKind(payment)).isInstanceOf(
                InvalidRequestParameterException.class).hasMessage(ORDER_CREATE_ERROR_5216.getMessage());
    }
}
