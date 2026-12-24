package com.wemakeprice.escrow.support.client.api;

import com.wemakeprice.escrow.common.dto.display.banner.Banner;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import java.util.List;
import org.springframework.cloud.netflix.feign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "front", url = "${feign.client.config.front.url}")
public interface FrontApiClient {

    /**
     * 주문서 띠배너 조회(토스 전용)
     */
    @GetMapping("/order/banner/toss-line")
    List<Banner> getTossLineBanner(
        @RequestHeader(WmpHeaderKey.USER_AGENT_TYPE) String userAgentType
    );
}
