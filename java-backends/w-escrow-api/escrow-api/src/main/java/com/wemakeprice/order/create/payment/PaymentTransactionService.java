package com.wemakeprice.order.create.payment;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class PaymentTransactionService {

    private static final List<ParentMethodCd> PG_METHOD = ImmutableList.of(ParentMethodCd.CARD, ParentMethodCd.RBANK, ParentMethodCd.PHONE, ParentMethodCd.EASY);

    private final Map<ParentMethodCd, PaymentApproveService> paymentApproveServiceMap = Maps.newEnumMap(ParentMethodCd.class);

    public PaymentTransactionService(PaymentApproveServiceForVBank vBankService
            , PaymentApproveServiceForPg pgService, PaymentApproveServiceForFree freeService) {

        paymentApproveServiceMap.put(ParentMethodCd.VBANK, vBankService);
        for (ParentMethodCd parentMethodCd : PG_METHOD) {
            paymentApproveServiceMap.put(parentMethodCd, pgService);
        }
        paymentApproveServiceMap.put(ParentMethodCd.FREE, freeService);
        paymentApproveServiceMap.put(ParentMethodCd.NONE, freeService);
    }

    public PgReturn approve(OrderRequest request) {
        ParentMethodCd parentMethodCd = request.getPaymentOrder().getPayment().getParentMethodCd();
        PaymentApproveService approveService = paymentApproveServiceMap.get(parentMethodCd);
        return approveService.approve(request);
    }
}
