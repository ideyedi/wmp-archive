package com.wemakeprice.order.api.v1.ordersheet.user;

import com.wemakeprice.escrow.api.mapper.order.OrderSelectSlaveMapper;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.payment.MemberCashReceipt;
import com.wemakeprice.green.crypto.CryptoService;
import org.jetbrains.annotations.NotNull;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.rule.OutputCapture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class OrderSheetMemberCashReceiptFinderTest {
    @Mock
    private OrderSelectSlaveMapper orderSelectSlaveMapper;
    @Mock
    private CryptoService cryptoService;
    @InjectMocks
    private OrderSheetMemberCashReceiptFinder orderSheetMemberCashReceiptFinder;

    @Rule
    public OutputCapture outputCapture = new OutputCapture();

    @Test
    public void 현금영수증_유형이_휴대폰번호일_경우_요청번호를_복호화한다() {
        // given
        long mid = 1L;
        String encryptMobile = "asbasdasdadsasdasd";
        String decryptMobile = "010-2222-3333";

        final MemberCashReceipt expectedResult = createMemberCashReceipt(Constants.CASH_RECEIPT_TYPE_M, encryptMobile);

        given(orderSelectSlaveMapper.selectSlaveMemberCashReceipt(mid)).willReturn(expectedResult);
        given(cryptoService.decryptMobile(encryptMobile)).willReturn(decryptMobile);

        // when
        final MemberCashReceipt result = orderSheetMemberCashReceiptFinder.findMemberCashReceipt(mid);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getCashReceiptNo()).isEqualTo(decryptMobile);

        verify(orderSelectSlaveMapper).selectSlaveMemberCashReceipt(mid);
        verify(cryptoService).decryptMobile(encryptMobile);
    }

    @Test
    public void 현금영수증_유형이_휴대폰번호가_아닌_경우_요청번호를_그대로_둔다() {
        // given
        long mid = 1L;
        String cashReceiptNo = "123-123-123";

        final MemberCashReceipt expectedResult = createMemberCashReceipt(Constants.CASH_RECEIPT_TYPE_C, cashReceiptNo);

        given(orderSelectSlaveMapper.selectSlaveMemberCashReceipt(mid)).willReturn(expectedResult);

        // when
        final MemberCashReceipt result = orderSheetMemberCashReceiptFinder.findMemberCashReceipt(mid);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getCashReceiptNo()).isEqualTo(cashReceiptNo);

        verify(orderSelectSlaveMapper).selectSlaveMemberCashReceipt(mid);
        verify(cryptoService, never()).decryptMobile(anyString());
    }

    @Test
    public void db조회시_에러가_발생해도_위로_전파되지_않는다() {
        // given
        long mid = 1L;

        given(orderSelectSlaveMapper.selectSlaveMemberCashReceipt(mid)).willThrow(new RuntimeException("db 조회시 에러"));

        // when
        final MemberCashReceipt result = orderSheetMemberCashReceiptFinder.findMemberCashReceipt(mid);

        // then
        assertThat(result).isNull();
        assertThat(outputCapture.toString()).contains("현금영수증 정보 조회 실패! mid : " + mid);

        verify(orderSelectSlaveMapper).selectSlaveMemberCashReceipt(mid);
        verify(cryptoService, never()).decryptMobile(anyString());
    }

    @Test
    public void 복호화시_에러가_발생해도_위로_전파되지_않는다() {
        long mid = 1L;
        String encryptMobile = "asbasdasdadsasdasd";

        final MemberCashReceipt expectedResult = createMemberCashReceipt(Constants.CASH_RECEIPT_TYPE_M, encryptMobile);

        given(orderSelectSlaveMapper.selectSlaveMemberCashReceipt(mid)).willReturn(expectedResult);
        given(cryptoService.decryptMobile(encryptMobile)).willThrow(new RuntimeException("복호화시 에러"));

        // when
        final MemberCashReceipt result = orderSheetMemberCashReceiptFinder.findMemberCashReceipt(mid);

        // then
        assertThat(result).isNull();
        assertThat(outputCapture.toString()).contains("현금영수증 정보 조회 실패! mid : " + mid);

        verify(orderSelectSlaveMapper).selectSlaveMemberCashReceipt(mid);
        verify(cryptoService).decryptMobile(encryptMobile);
    }

    @NotNull
    private MemberCashReceipt createMemberCashReceipt(String cashReceiptType, String cashReceiptNo) {
        final MemberCashReceipt expectedResult = new MemberCashReceipt();
        expectedResult.setCashReceiptType(cashReceiptType);
        expectedResult.setCashReceiptNo(cashReceiptNo);
        return expectedResult;
    }
}