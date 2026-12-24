package com.wemakeprice.escrow.api.service.stock;

import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;
import org.springframework.stereotype.Service;

@Service
public class StockServiceNone implements StockService {
    @Override
    public boolean restore(StockCancelRequest stockCancelRequest) {
        return false;
    }

    @Override
    public boolean use(PaymentOrder paymentOrder) {
        return false;
    }

    @Override
    public boolean claimRestore(ClaimOrderCancelParam claimOrderCancelParam) {
        return false;
    }
}
