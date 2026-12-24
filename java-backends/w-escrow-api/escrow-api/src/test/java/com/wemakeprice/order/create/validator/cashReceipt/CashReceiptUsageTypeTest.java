package com.wemakeprice.order.create.validator.cashReceipt;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import static com.wemakeprice.order.create.validator.cashReceipt.CashReceiptType.CashReceiptUsageType;

public class CashReceiptUsageTypeTest {

    @Rule
    public ExpectedException expectedException = ExpectedException.none();

    @Test
    public void 현금영수증을_신청안했을때_아무것도_확인하지_않음(){
        //given
        CashReceiptUsageType cashReceiptUsageType = CashReceiptUsageType.RN;

        //when
        cashReceiptUsageType.validate(null, null);
    }

    @Test
    public void 개인소득공제용으로_현금영수증을_신청했을때_현금영수증_요청타입과_현금영수증_요청번호_확인(){
        //given
        CashReceiptUsageType cashReceiptUsageType = CashReceiptUsageType.RP;
        CashReceiptType cashReceiptType = CashReceiptType.M;
        String cashReceiptNo = "01012341234";

        //when
        cashReceiptUsageType.validate(cashReceiptType, cashReceiptNo);

        //then
    }

    @Test
    public void 개인소득공제용으로_현금영수증을_신청했을때_현금영수증_요청번호가_없으면_예외(){
        //given
        CashReceiptUsageType cashReceiptUsageType = CashReceiptUsageType.RP;
        CashReceiptType cashReceiptType = CashReceiptType.M;

        //expect
        expectedException.expect(IllegalArgumentException.class);
        expectedException.expectMessage("현금영수증 요청번호를 입력해주세요.");

        //when
        cashReceiptUsageType.validate(cashReceiptType, null);
    }

    @Test
    public void 개인소득공제용으로_현금영수증을_신청했을때_현금영수증_요청타입이_맞지않으면_예외(){
        //given
        CashReceiptUsageType cashReceiptUsageType = CashReceiptUsageType.RP;
        CashReceiptType cashReceiptType = CashReceiptType.V;
        String cashReceiptNo = "123";

        //expect
        expectedException.expect(IllegalArgumentException.class);
        expectedException.expectMessage("현금영수증 유형의 용도가 올바르지 않습니다.");

        //when
        cashReceiptUsageType.validate(cashReceiptType, cashReceiptNo);
    }

    @Test
    public void 사업자증빙용으로_현금영수증을_신청했을때_현금영수증_요청타입과_현금영수증_요청번호_확인(){
        //given
        CashReceiptUsageType cashReceiptUsageType = CashReceiptUsageType.RS;
        CashReceiptType cashReceiptType = CashReceiptType.V;
        String cashReceiptNo = "123";

        //when
        cashReceiptUsageType.validate(cashReceiptType, cashReceiptNo);

        //then
    }

    @Test
    public void 사업자증빙용으로_현금영수증을_신청했을때_현금영수증_요청번호가_없으면_예외(){
        //given
        CashReceiptUsageType cashReceiptUsageType = CashReceiptUsageType.RS;
        CashReceiptType cashReceiptType = CashReceiptType.V;

        //expect
        expectedException.expect(IllegalArgumentException.class);
        expectedException.expectMessage("현금영수증 요청번호를 입력해주세요.");

        //when
        cashReceiptUsageType.validate(cashReceiptType, null);
    }

    @Test
    public void 사업자증빙용으로_현금영수증을_신청했을때_현금영수증_요청타입이_맞지않으면_예외(){
        //given
        CashReceiptUsageType cashReceiptUsageType = CashReceiptUsageType.RS;
        CashReceiptType cashReceiptType = CashReceiptType.M;
        String cashReceiptNo = "123";

        //expect
        expectedException.expect(IllegalArgumentException.class);
        expectedException.expectMessage("현금영수증 유형의 용도가 올바르지 않습니다.");

        //when
        cashReceiptUsageType.validate(cashReceiptType, cashReceiptNo);
    }

    @Test
    public void testCashReceiptTypeFind(){
        //given
        String wrongCashReceiptType = "wrongCashReceiptType";

        //expect
        expectedException.expect(IllegalArgumentException.class);
        expectedException.expectMessage("현금영수증 유형이 올바르지 않습니다.");

        //when
        CashReceiptType.find(wrongCashReceiptType);
    }

    @Test
    public void testCashReceiptUsageTypeFind(){
        //given
        String wrongCashReceiptUsageType = "wrongCashReceiptUsageType";

        //expect
        expectedException.expect(IllegalArgumentException.class);
        expectedException.expectMessage("현금영수증 용도가 올바르지 않습니다.");

        //when
        CashReceiptUsageType.find(wrongCashReceiptUsageType);
    }
}