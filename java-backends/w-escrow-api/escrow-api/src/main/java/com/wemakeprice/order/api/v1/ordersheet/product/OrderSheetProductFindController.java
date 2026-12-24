package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.OrderSheetProductRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.OrderSheetProductResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.wemakeprice.order.LogMarker.ORDER_SHEET_INFO;

@Slf4j
@RestController
@RequestMapping("/v1/ordersheet/")
@Api(description = "주문서")
@RequiredArgsConstructor
public class OrderSheetProductFindController {

    private final OrderSheetProductFinder orderSheetProductFinder;
    private final OrderSheetCartPathUpdater orderSheetCartPathUpdater;

    @ApiOperation(value = "주문서 상품 조회")
    @PostMapping("/products")
    public OrderSheetProductResponse find(
            @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid,
            @RequestHeader(value = WmpHeaderKey.CART_INFO, required = false) @ApiParam(value = "장바구니 정보 헤더", defaultValue = "") String cartHeaderStr,
            @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) @ApiParam(value = "플랫폼 정보", defaultValue = "") UserAgentType userAgentType,
            @RequestBody OrderSheetProductRequest request) throws Exception {
        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        request.setMid(mid);
        request.setSessionId(cartHeader.getSessionId());
        request.setCartNo(cartHeader.getCartNo());
        request.setUserAgentType(userAgentType);
        OrderSheetProductResponse response = orderSheetProductFinder.find(request);

        orderSheetCartPathUpdater.cartPathUpdate(response, request);
        log.info(ORDER_SHEET_INFO, ">>> 주문서 진입 및 최초조회 END - userAgentType Info : {}", userAgentType);
        return response;
    }
}
