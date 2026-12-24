package com.wemakeprice.order.create.payment;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.service.order.product.ApiRequestService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.green.web.client.header.UserAgentType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder.anOrderRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class PaymentApproveServiceForPgTest {
    @InjectMocks
    private PaymentApproveServiceForPg service;
    @Mock
    private ApiRequestService apiRequestService;

    @Before
    public void setup() {
        HttpRequestHelper.createWeMakePriceAppRequest();
    }

    @Test
    public void testApprove_mobile() {
        OrderRequest request = anOrderRequest().withUserAgentType(UserAgentType.APP).build();

        PgReturn expected = new PgReturn();
        given(apiRequestService.connectionPaymentServerForMobile(request.getPaymentOrder(), request.getTotalOrderPrice())).willReturn(expected);

        PgReturn result = service.approve(request);
        assertThat(result).isEqualTo(expected);
    }

    @Test
    public void testApprove_pc() {
        OrderRequest request = anOrderRequest().withUserAgentType(UserAgentType.PC).build();

        PgReturn expected = new PgReturn();
        given(apiRequestService.connectionPaymentServer(request.getPaymentOrder(), request.getTotalOrderPrice())).willReturn(expected);

        PgReturn result = service.approve(request);
        assertThat(result).isEqualTo(expected);
    }
}