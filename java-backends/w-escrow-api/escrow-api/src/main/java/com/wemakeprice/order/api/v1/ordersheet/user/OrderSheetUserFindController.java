package com.wemakeprice.order.api.v1.ordersheet.user;

import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.OrderSheetUserRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.OrderSheetUserResponse;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/v1/ordersheet/user")
@RequiredArgsConstructor
public class OrderSheetUserFindController {
    private final OrderSheetUserFinder orderSheetUserFinder;

    @PostMapping("")
    public OrderSheetUserResponse find(
            @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid,
            @RequestHeader(value = WmpHeaderKey.CART_INFO, required = false) @ApiParam(value = "장바구니 정보 헤더", defaultValue = "") String cartHeaderStr) throws Exception {
        OrderSheetUserRequest request = new OrderSheetUserRequest();
        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        request.setMid(mid);
        request.setSessionId(cartHeader.getSessionId());
        request.setCartNo(cartHeader.getCartNo());
        return orderSheetUserFinder.find(request);
    }
}
