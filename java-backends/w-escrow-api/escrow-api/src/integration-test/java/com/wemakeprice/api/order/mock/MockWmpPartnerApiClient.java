package com.wemakeprice.api.order.mock;

import com.wemakeprice.escrow.api.service.order.realtime.WmpPartnerApiClient;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerCheckResponse;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerPriceRequest;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerStockRequest;
import com.wemakeprice.escrow.common.dto.response.ResponseObject;
import java.net.URI;

public class MockWmpPartnerApiClient implements WmpPartnerApiClient {

    @Override
    public ResponseObject<WmpPartnerCheckResponse> stockCheck(URI uri, WmpPartnerStockRequest request) {
        WmpPartnerCheckResponse data = WmpPartnerCheckResponse.create(request.getPartnerId(), "Y");

        return ResponseObject.successBody(data);
    }

    @Override
    public ResponseObject<WmpPartnerCheckResponse> priceCheck(URI uri, WmpPartnerPriceRequest request) {
        WmpPartnerCheckResponse data = WmpPartnerCheckResponse.create(request.getPartnerId(), "Y");

        return ResponseObject.successBody(data);
    }
}
