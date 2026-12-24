package com.wemakeprice.escrow.api.service.stock;

import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;

public interface StockService {
    boolean restore(StockCancelRequest stockCancelRequest);

    boolean use(PaymentOrder paymentOrder);

    boolean claimRestore(ClaimOrderCancelParam claimOrderCancelParam);
}
