package com.wemakeprice.order.adaptor.v1.ordersheet.user;

import com.wemakeprice.order.adaptor.v1.ordersheet.OrderAdaptorUtil;
import com.wemakeprice.order.adaptor.v1.ordersheet.OrderApiIOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("OrderSheetUserAdaptor")
@RequiredArgsConstructor
public class UserAdaptor {

    private final UserApi userApi;

    public OrderSheetUserResponse find() throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(userApi.find().execute()));
    }
}
