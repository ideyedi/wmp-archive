package com.wemakeprice.escrow.api.service.order.realtime;

import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceError;
import com.wemakeprice.escrow.api.core.exception.RealTimeStockPriceException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;
import feign.RetryableException;
import java.net.URI;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class RealTimeCheckPartnerDelegator<Q, S> {

    public abstract void stockCheck(PartnerStockMapping partnerStockMapping, OrderRequest orderRequest);

    protected abstract Q makeStockCheckRequest(OrderRequest orderRequest, String partnerId);

    protected abstract List<Q> makeStockCheckRequests(OrderRequest orderRequest, String partnerId);

    protected abstract S callStockCheckApi(URI uri, Q request);

    protected S getStockCheckResponse(PartnerStockMapping partnerStockMapping, Q request) {
        try {
            URI uri = URI.create(partnerStockMapping.getPartnerMappingUrl());
            return this.callStockCheckApi(uri, request);

        } catch (RetryableException re) {
            throw RealTimeStockPriceException.builder(RealTimeStockPriceError.STOCK_TIMEOUT)
                .partnerId(partnerStockMapping.getPartnerId())
                .partnerNm(partnerStockMapping.getPartnerNm())
                .request(request)
                .build();

        } catch (Exception e) {
            throw RealTimeStockPriceException.builder(RealTimeStockPriceError.STOCK_INTERNAL_ERROR)
                .partnerId(partnerStockMapping.getPartnerId())
                .partnerNm(partnerStockMapping.getPartnerNm())
                .request(request)
                .cause(e)
                .build();
        }
    }
}
