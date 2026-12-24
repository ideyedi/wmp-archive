package com.wemakeprice.order.adaptor.v1.ordersheet.display;

import com.wemakeprice.order.adaptor.v1.ordersheet.OrderAdaptorUtil;
import com.wemakeprice.order.adaptor.v1.ordersheet.OrderApiIOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DisplayAdaptor {

    private final DisplayApi displayApi;

    public OrderSheetDisplayControlResponse ordersheet(OrderSheetDisplayControlRequest request) throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(displayApi.ordersheet(request).execute()));
    }
}
