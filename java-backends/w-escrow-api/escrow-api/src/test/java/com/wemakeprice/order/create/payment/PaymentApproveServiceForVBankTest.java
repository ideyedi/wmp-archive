package com.wemakeprice.order.create.payment;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.api.core.gateway.ResourceClientWrapper;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.escrow.common.dto.pg.PgSetOrder;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.green.web.client.model.ResponseObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.core.ParameterizedTypeReference;

import static com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder.anOrderRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class PaymentApproveServiceForVBankTest {
    @InjectMocks
    private PaymentApproveServiceForVBank service;

    @Mock
    private ResourceClientWrapper resourceClientWrapper;

    @Mock
    private PgSetOrderCreator pgSetOrderCreator;

    @Test
    public void testApprove() {
        HttpRequestHelper.createWeMakePriceAppRequest();
        OrderRequest orderRequest = anOrderRequest().build();

        PgSetOrder pgSetOrder = new PgSetOrder();
        given(pgSetOrderCreator.create(orderRequest.getPaymentOrder(), orderRequest.getTotalOrderPrice())).willReturn(pgSetOrder);

        PgReturn expected = new PgReturn();
        ResponseObject<PgReturn> apiResponse = new ResponseObject<>();
        apiResponse.setData(expected);

        given(resourceClientWrapper.postForResponseObject(
                "payment", pgSetOrder, ApiName.VBANK_PROCESS.getPath(),
                new ParameterizedTypeReference<ResponseObject<PgReturn>>() {
                })).willReturn(apiResponse);

        PgReturn result = service.approve(orderRequest);

        assertThat(result).isEqualTo(expected);
    }
}
