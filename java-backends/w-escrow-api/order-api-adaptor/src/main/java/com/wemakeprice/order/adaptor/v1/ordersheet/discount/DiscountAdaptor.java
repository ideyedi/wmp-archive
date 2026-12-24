package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import com.wemakeprice.order.adaptor.v1.ordersheet.OrderAdaptorUtil;
import com.wemakeprice.order.adaptor.v1.ordersheet.OrderApiIOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DiscountAdaptor {

    private final DiscountApi discountApi;

    public AutoDiscountResponse autoApply(long cartPathNo, AutoDiscountRequest autoDiscountRequest) throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(discountApi.autoApply(cartPathNo, autoDiscountRequest).execute()));
    }

    public DiscountResponse find(DiscountRequest request) throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(discountApi.find(request).execute()));
    }
}