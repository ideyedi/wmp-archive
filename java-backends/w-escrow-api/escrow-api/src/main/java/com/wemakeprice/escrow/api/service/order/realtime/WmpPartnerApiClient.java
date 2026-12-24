package com.wemakeprice.escrow.api.service.order.realtime;

import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerCheckResponse;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerPriceRequest;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerStockRequest;
import com.wemakeprice.escrow.common.dto.response.ResponseObject;
import java.net.URI;
import org.springframework.cloud.netflix.feign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "realTimeCheck", url = "NOT_USED")
public interface WmpPartnerApiClient {

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseObject<WmpPartnerCheckResponse> stockCheck(URI uri, @RequestBody WmpPartnerStockRequest request);

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseObject<WmpPartnerCheckResponse> priceCheck(URI uri, @RequestBody WmpPartnerPriceRequest request);
}
