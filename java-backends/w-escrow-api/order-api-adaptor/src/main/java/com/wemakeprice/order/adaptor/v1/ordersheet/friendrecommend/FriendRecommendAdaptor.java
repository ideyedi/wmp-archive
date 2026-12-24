package com.wemakeprice.order.adaptor.v1.ordersheet.friendrecommend;

import com.wemakeprice.order.adaptor.v1.ordersheet.OrderAdaptorUtil;
import com.wemakeprice.order.adaptor.v1.ordersheet.OrderApiIOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FriendRecommendAdaptor {

    private final FriendRecommendApi friendRecommendApi;

    public ReceivePolicyResponse findReceivePolicy(Long dealProdNo, String dealProdClassification) throws OrderApiIOException {
        return OrderAdaptorUtil.tryWithException(() ->
            OrderAdaptorUtil.toResponse(friendRecommendApi.findReceivePolicy(dealProdNo, dealProdClassification).execute()));
    }
}
