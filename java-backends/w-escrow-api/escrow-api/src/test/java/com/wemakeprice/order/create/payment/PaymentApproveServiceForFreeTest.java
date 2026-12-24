package com.wemakeprice.order.create.payment;

import com.wemakeprice.HttpRequestHelper;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import org.junit.Test;

import static com.wemakeprice.escrow.api.service.order.production.request.OrderRequestBuilder.anOrderRequest;
import static com.wemakeprice.escrow.common.Constants.PG_RESULT_CODE_SUCCESS;
import static org.assertj.core.api.Assertions.assertThat;

public class PaymentApproveServiceForFreeTest {
    @Test
    public void testApprove() {
        PaymentApproveServiceForFree service = new PaymentApproveServiceForFree();

        HttpRequestHelper.createWeMakePriceAppRequest();
        PgReturn result = service.approve(anOrderRequest().build());
        assertThat(result.getReceiveCd()).isEqualTo(PG_RESULT_CODE_SUCCESS);
    }

}