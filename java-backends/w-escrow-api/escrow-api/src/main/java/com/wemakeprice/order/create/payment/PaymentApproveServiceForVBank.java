package com.wemakeprice.order.create.payment;

import com.wemakeprice.escrow.api.core.gateway.ResourceClientWrapper;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.escrow.common.dto.pg.PgSetOrder;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.green.web.client.model.ResponseObject;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import static com.wemakeprice.order.LogMarker.ORDER_CREATE_STEP;


@Slf4j
@Service
@AllArgsConstructor
public class PaymentApproveServiceForVBank implements PaymentApproveService {
    private ResourceClientWrapper resourceClientWrapper;

    private PgSetOrderCreator pgSetOrderCreator;

    @Override
    public PgReturn approve(OrderRequest request) {
        log.info(ORDER_CREATE_STEP, "STEP-20000_vbankProcess");
        return process(pgSetOrderCreator.create(request.getPaymentOrder(), request.getTotalOrderPrice()));
    }

    private PgReturn process(PgSetOrder pgSetOrder) {
        ResponseObject<PgReturn> responseObject = resourceClientWrapper.postForResponseObject(
                "payment", pgSetOrder, ApiName.VBANK_PROCESS.getPath(),
                new ParameterizedTypeReference<ResponseObject<PgReturn>>() {
                });
        PgReturn resultPgReturn = responseObject.getData();
        return resultPgReturn;
    }
}
