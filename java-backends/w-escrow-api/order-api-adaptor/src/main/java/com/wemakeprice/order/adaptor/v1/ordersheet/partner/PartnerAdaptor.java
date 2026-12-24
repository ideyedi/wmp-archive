package com.wemakeprice.order.adaptor.v1.ordersheet.partner;

import com.wemakeprice.order.adaptor.v1.ordersheet.OrderAdaptorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PartnerAdaptor {

    private final PartnerApi partnerApi;

    public String findSellerGiftOrderYn(String partnerId) {
        return OrderAdaptorUtil.tryWithException(() ->
            OrderAdaptorUtil.toResponse(partnerApi.findSellerGiftOrderYn(partnerId).execute()));
    }
}
