package com.wemakeprice.order.create.payment;

import com.wemakeprice.escrow.api.service.order.product.ApiRequestService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.green.web.client.header.UserAgentType;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class PaymentApproveServiceForPg implements PaymentApproveService {
    private ApiRequestService apiRequestService;

    @Override
    public PgReturn approve(OrderRequest request) {
        PaymentOrder paymentOrder = request.getPaymentOrder();
        log.info("STEP-20000_connectionPaymentServer");
        //PC와 Mobile DTO 분리
        //FIXME 하나로 처리 가능할 듯 한데, 동일 로직이 분리됨. PgSetAuth, PgMobileSetAuth ...
        if (isMobile(paymentOrder.getUserAgentType())) {
            return apiRequestService.connectionPaymentServerForMobile(paymentOrder, request.getTotalOrderPrice());
        } else {
            return apiRequestService.connectionPaymentServer(paymentOrder, request.getTotalOrderPrice());
        }
    }

    private boolean isMobile(UserAgentType userAgentType) {
        return userAgentType == UserAgentType.MWEB || userAgentType == UserAgentType.APP;
    }
}
