package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import com.wemakeprice.order.adaptor.v1.ordersheet.OrderAdaptorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductAdaptor {

    private final ProductApi productApi;

    public OrderSheetProductResponse find(OrderSheetProductRequest request) {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(productApi.find(request).execute()));
    }
}
