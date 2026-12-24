package com.wemakeprice.escrow.domain.order.create;

import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.payment.AccountDto;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.Refund;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.builder.UserBuilder;
import com.wemakeprice.order.builder.create.PaymentOrderBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;


@RunWith(MockitoJUnitRunner.class)
public class RefundAccountServiceTest {

    @InjectMocks
    private RefundAccountService refundAccountService;

    @Mock
    private UserInfoService userInfoService;

    @Test
    public void 이전_환불유형이_달라서_업데이트() throws Exception {
        User user = UserBuilder.anUser().build();
        user.setBankAccountNo("12345");
        user.setRefundType("POINT");
        user.setUserName("James");
        user.setBankCode("010");

        PaymentOrder paymentOrder = PaymentOrderBuilder.aPaymentOrder()
                .withUser(user)
                .withRefund(aRefund())
                .build();

        refundAccountService.validateAndSave(paymentOrder);

        verify(userInfoService).addOrModifyAccountAndRefundType(any(), any());
    }

    private Refund aRefund() {
        Refund refund = new Refund();

        AccountDto account = new AccountDto();
        account.setUserName("James");
        account.setAccountNumber("12345");
        account.setBankCode("010");
        account.setBankName("위메프");

        refund.setAccountDto(account);
        refund.setRefundType("ACCOUNT");
        return refund;
    }
}