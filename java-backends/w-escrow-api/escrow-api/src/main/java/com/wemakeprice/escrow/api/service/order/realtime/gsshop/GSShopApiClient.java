package com.wemakeprice.escrow.api.service.order.realtime.gsshop;

import com.wemakeprice.escrow.common.dto.realtime.gsshop.GSShopProduct;
import java.net.URI;
import org.springframework.cloud.netflix.feign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "realTimeCheck", url = "NOT_USED")
public interface GSShopApiClient {

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    GSShopProduct stockCheck(URI uri, @RequestBody GSShopProduct request);
}
