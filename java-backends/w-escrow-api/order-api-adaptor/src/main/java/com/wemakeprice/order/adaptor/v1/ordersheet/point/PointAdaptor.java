package com.wemakeprice.order.adaptor.v1.ordersheet.point;

import com.wemakeprice.order.adaptor.v1.ordersheet.OrderAdaptorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PointAdaptor {

    private final PointApi pointApi;

    public PointResponse find() {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(pointApi.find().execute()));
    }
}
