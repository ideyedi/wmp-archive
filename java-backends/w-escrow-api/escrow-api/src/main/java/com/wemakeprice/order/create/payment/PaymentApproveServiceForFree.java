package com.wemakeprice.order.create.payment;

import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import org.springframework.stereotype.Service;

import static com.wemakeprice.escrow.common.Constants.PG_RESULT_CODE_SUCCESS;

@Service
public class PaymentApproveServiceForFree implements PaymentApproveService {
    @Override
    public PgReturn approve(OrderRequest request) {
        /* 0원결제에 대한 결제데이터 변경 */
        PgReturn pgReturn = new PgReturn();
        pgReturn.setReceiveCd(PG_RESULT_CODE_SUCCESS);
        return pgReturn;
    }
}
