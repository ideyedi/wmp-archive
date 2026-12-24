package com.wemakeprice.escrow.api.service.order.production.request.validator;

import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;

public interface OrderRequestValidator {

    void validate(OrderRequest orderRequest);
}
