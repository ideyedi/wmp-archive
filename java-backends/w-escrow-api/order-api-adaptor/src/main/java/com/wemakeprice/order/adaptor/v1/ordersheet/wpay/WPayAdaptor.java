package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

import com.wemakeprice.order.adaptor.v1.ordersheet.OrderAdaptorUtil;
import com.wemakeprice.order.adaptor.v1.ordersheet.OrderApiIOException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component("OrderSheetWPayAdaptor")
@RequiredArgsConstructor
public class WPayAdaptor {

    private final WPayApi wPayApi;

    @Value("${internal.wpay.key}")
    private String key;

    @Deprecated
    public WPayOrderSheetResponse findToken(long mid, String wonderMid) throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(wPayApi.findTokens(mid, key, wonderMid).execute()));
    }

    @Deprecated
    public WPayOrderSheetPolicyResponse findPolicy() throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(wPayApi.findPolicy(key).execute()));
    }

    public WPayOrderSheetResponse findTokenV3(long mid, String wonderMid) throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(wPayApi.findTokensV3(mid, key, wonderMid).execute()));
    }

    public WPayOrderSheetPolicyResponse findPolicyV3() throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
                OrderAdaptorUtil.toResponse(wPayApi.findPolicyV3(key).execute()));
    }
}
