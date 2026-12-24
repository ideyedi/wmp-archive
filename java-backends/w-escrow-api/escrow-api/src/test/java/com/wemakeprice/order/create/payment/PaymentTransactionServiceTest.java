package com.wemakeprice.order.create.payment;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import org.junit.Before;
import org.junit.Test;

import static com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder.anOrderRequest;
import static org.assertj.core.api.Java6Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class PaymentTransactionServiceTest {
    private PaymentTransactionService service;

    private PaymentApproveServiceForPg pg;
    private PaymentApproveServiceForVBank vBank;
    private PaymentApproveServiceForFree free;

    @Before
    public void setup() {
        pg = mock(PaymentApproveServiceForPg.class);
        vBank = mock(PaymentApproveServiceForVBank.class);
        free = mock(PaymentApproveServiceForFree.class);
        service = new PaymentTransactionService(vBank, pg, free);
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void testVBank() {
        OrderRequest request = anOrderRequest()
                .withPaymentParentMethod(ParentMethodCd.VBANK)
                .build();

        PgReturn expected = new PgReturn();
        given(vBank.approve(request)).willReturn(expected);

        PgReturn result = service.approve(request);
        assertThat(result).isEqualTo(expected);
    }

    @Test
    public void testPg_CARD() {
        OrderRequest request = anOrderRequest()
                .withPaymentParentMethod(ParentMethodCd.CARD)
                .build();

        PgReturn expected = new PgReturn();
        given(pg.approve(request)).willReturn(expected);

        assertThat(service.approve(request)).isEqualTo(expected);
    }

    @Test
    public void testPg_RBANK() {
        OrderRequest request = anOrderRequest()
                .withPaymentParentMethod(ParentMethodCd.RBANK)
                .build();

        PgReturn expected = new PgReturn();
        given(pg.approve(request)).willReturn(expected);

        assertThat(service.approve(request)).isEqualTo(expected);
    }

    @Test
    public void testFree() {
        OrderRequest request = anOrderRequest()
                .withPaymentParentMethod(ParentMethodCd.FREE)
                .build();

        PgReturn expected = new PgReturn();
        given(free.approve(request)).willReturn(expected);

        assertThat(service.approve(request)).isEqualTo(expected);
    }

    @Test
    public void testNone() {
        OrderRequest request = anOrderRequest()
                .withPaymentParentMethod(ParentMethodCd.NONE)
                .build();

        PgReturn expected = new PgReturn();
        given(free.approve(request)).willReturn(expected);

        assertThat(service.approve(request)).isEqualTo(expected);
    }
}