package com.wemakeprice.order.create.payment;

import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;

public interface PaymentApproveService {
    PgReturn approve(OrderRequest request);
}
