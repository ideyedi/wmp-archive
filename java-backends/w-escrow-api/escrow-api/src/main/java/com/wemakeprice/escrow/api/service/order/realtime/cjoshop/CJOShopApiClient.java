package com.wemakeprice.escrow.api.service.order.realtime.cjoshop;

import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopOrderInfo;
import com.wemakeprice.escrow.common.dto.realtime.cjoshop.CJOShopStockRemainInfo;
import java.net.URI;
import org.springframework.cloud.netflix.feign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "realTimeCheck", url = "NOT_USED")
public interface CJOShopApiClient {

    @PostMapping(consumes = MediaType.APPLICATION_XML_VALUE)
    CJOShopStockRemainInfo stockCheck(URI uri, @RequestBody CJOShopOrderInfo request);
}
