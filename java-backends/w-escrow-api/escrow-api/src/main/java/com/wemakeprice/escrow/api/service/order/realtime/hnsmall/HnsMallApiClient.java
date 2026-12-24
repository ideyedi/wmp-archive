package com.wemakeprice.escrow.api.service.order.realtime.hnsmall;

import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockRequest;
import com.wemakeprice.escrow.common.dto.realtime.hnsmall.HnsMallStockResponse;
import java.net.URI;
import org.springframework.cloud.netflix.feign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "realTimeCheck", url = "NOT_USED")
public interface HnsMallApiClient {

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    HnsMallStockResponse stockCheck(URI uri, @RequestBody HnsMallStockRequest request);
}
