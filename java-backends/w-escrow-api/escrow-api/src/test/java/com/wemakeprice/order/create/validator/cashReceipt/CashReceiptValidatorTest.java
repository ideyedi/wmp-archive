package com.wemakeprice.order.create.validator.cashReceipt;

import com.wemakeprice.escrow.api.service.cashReceipt.CashReceiptService;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import org.jetbrains.annotations.NotNull;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static com.wemakeprice.order.create.validator.cashReceipt.CashReceiptType.CashReceiptUsageType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.Silent.class)
public class CashReceiptValidatorTest {
    @InjectMocks
    private CashReceiptValidator validator;

    @Mock
    private CashReceiptService cashReceiptService;

    @Rule
    public ExpectedException expectedException = ExpectedException.none();

    private String cashReceiptNo = "12354";

    @Test
    public void 현금영수증_휴대폰번호일때_정상() {
        //given
        given(cashReceiptService.isSkipCashReceiptValidationForOrder(any(Payment.class), anyList())).willReturn(false);
        CashReceiptType cashReceiptType = CashReceiptType.M;

        CashReceiptValidationRequest request = createRequest(cashReceiptType.getUsageType(), cashReceiptType);

        //when
        validator.validate(request);

        //then
        verify(cashReceiptService).isSkipCashReceiptValidationForOrder(any(Payment.class),anyList());
    }

    @Test
    public void 현금영수증_현금영수증카드번호일때_정상() {
        //given
        given(cashReceiptService.isSkipCashReceiptValidationForOrder(any(Payment.class), anyList())).willReturn(false);
        CashReceiptType cashReceiptType = CashReceiptType.C;

        CashReceiptValidationRequest request = createRequest(cashReceiptType.getUsageType(), cashReceiptType);

        //when
        validator.validate(request);

        //then
        verify(cashReceiptService).isSkipCashReceiptValidationForOrder(any(Payment.class),anyList());
    }

    @Test
    public void 현금영수증_사업자번호일때_정상() {
        //given
        given(cashReceiptService.isSkipCashReceiptValidationForOrder(any(Payment.class), anyList())).willReturn(false);
        CashReceiptType cashReceiptType = CashReceiptType.V;

        CashReceiptValidationRequest request = createRequest(cashReceiptType.getUsageType(), cashReceiptType);

        //when
        validator.validate(request);

        //then
        verify(cashReceiptService).isSkipCashReceiptValidationForOrder(any(Payment.class),anyList());
    }

    @Test
    public void 현금영수증_신청안함일때_정상() {
        //given
        given(cashReceiptService.isSkipCashReceiptValidationForOrder(any(Payment.class), anyList())).willReturn(false);
        CashReceiptValidationRequest request = createRequest(CashReceiptUsageType.RN, null);

        //when
        validator.validate(request);

        //then
        verify(cashReceiptService).isSkipCashReceiptValidationForOrder(any(Payment.class),anyList());
    }


    @Test
    public void 상품카테고리와_결제수단에_따라_현금영수증_검증이_필요없는_경우() {
        //given
        given(cashReceiptService.isSkipCashReceiptValidationForOrder(any(Payment.class), anyList())).willReturn(true);
        CashReceiptType cashReceiptType = CashReceiptType.M;

        CashReceiptUsageType cashReceiptUsageType = mock(CashReceiptUsageType.class);
        CashReceiptValidationRequest request = createRequest(cashReceiptUsageType, cashReceiptType);

        //when
        validator.validate(request);

        //then
        verify(cashReceiptService).isSkipCashReceiptValidationForOrder(any(Payment.class), anyList());
        verify(cashReceiptUsageType, never()).validate(cashReceiptType, cashReceiptNo);
    }

    @Test
    public void 현금영수증용도가_없을_경우_예외() {
        //given
        given(cashReceiptService.isSkipCashReceiptValidationForOrder(any(Payment.class), anyList())).willReturn(false);
        CashReceiptType cashReceiptType = CashReceiptType.M;

        CashReceiptValidationRequest request = createRequest(cashReceiptType.getUsageType(), cashReceiptType);
        request.setCashReceiptUsage(null);

        //expect
        expectedException.expect(IllegalArgumentException.class);
        expectedException.expectMessage("현금영수증 용도가 올바르지 않습니다.");

        //when
        validator.validate(request);
    }

    @NotNull
    private CashReceiptValidationRequest createRequest(CashReceiptUsageType usageType, CashReceiptType type) {
        Payment payment = new Payment();
        payment.setCashReceiptUsage(usageType.name());
        payment.setCashReceiptType(type != null ? type.name() : null);
        payment.setCashReceiptNo(cashReceiptNo);

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setPayment(payment);
        paymentOrder.setBundleList(Collections.emptyList());

        return CashReceiptValidationRequest.of(paymentOrder);
    }
}
