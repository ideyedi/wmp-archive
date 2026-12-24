package com.wemakeprice.escrow.api.controller.toss;

import com.wemakeprice.escrow.api.service.toss.TossService;
import com.wemakeprice.escrow.common.dto.toss.request.TossGetCartsRequest;
import com.wemakeprice.escrow.common.dto.toss.request.TossOrderRequest;
import com.wemakeprice.escrow.common.dto.toss.response.TossGetCartsResponse;
import com.wemakeprice.escrow.common.dto.toss.response.TossOrderResponse;
import com.wemakeprice.escrow.common.dto.toss.response.TossResponse;
import com.wemakeprice.escrow.common.dto.toss.response.TossResponseData;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.order.toss.creator.TossResponseCreator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RequestMapping("/toss/v1/user")
@RestController
public class TossController {

    private final TossService tossService;

    public static final String X_REQUEST_ID = "X-Request-Id";

    @PostMapping(value = "/cart/get-carts", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public TossResponse<TossResponseData> getCarts(
            @RequestHeader(value = X_REQUEST_ID) String xRequestId,
            @RequestHeader(value = WmpHeaderKey.USER_AGENT) String wmpUserAgent,
            @RequestBody @Validated TossGetCartsRequest request) {
        log.info("[TOSS][getCarts][X-Request-Id={}, wmp-user-agent={}, request={}]", xRequestId, wmpUserAgent, request);

        TossGetCartsResponse data = tossService.getCarts(wmpUserAgent, request);
        log.info("[TOSS][getCarts][X-Request-Id={}, data={}]", xRequestId, data);

        return TossResponseCreator.success(data);
    }

    @PostMapping(value = "/order/request", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public TossResponse<TossResponseData> orderRequest(
            @RequestHeader(value = X_REQUEST_ID) String xRequestId,
            @RequestBody @Validated TossOrderRequest request) {
        log.info("[TOSS][orderRequest][X-Request-Id={}, request={}]", xRequestId, request);

        TossOrderResponse data = tossService.orderRequest(xRequestId, request);
        log.info("[TOSS][orderRequest][X-Request-Id={}, data={}]", xRequestId, data);

        return TossResponseCreator.success(data);
    }
}
