package com.wemakeprice.escrow.api.controller;

import static com.wemakeprice.order.LogMarker.ORDER_SHEET_INFO;

import com.wemakeprice.escrow.api.service.order.OrderPaymentService;
import com.wemakeprice.escrow.api.service.order.OrderSheetService;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.order.OrderPaymentResponse;
import com.wemakeprice.escrow.common.dto.payment.BankAccountVerifyParam;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import com.wemakeprice.order.ordersheet.OrderSheetRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import javax.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by we on 2017- 2- 14.
 */
@Api(tags = "장바구니-주문서 API")
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/order")
public class OrderSheetController {

    private final OrderSheetService orderSheetService;
    private final OrderPaymentService orderPaymentService;

    /**
     * 장바구니 -> 주문서 이동
     * 주문대상 상품 조회
     */
    @ApiOperation(value = "주문서-조회 (PC)")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartResponse.class)
    })
    @ApiImplicitParams({
        @ApiImplicitParam(name = "selectionYn", dataType = "string", paramType = "query", value = "주문선택여부(Y:주문대상상품,N:주문비대상상품)", defaultValue = "N")
        , @ApiImplicitParam(name = "purchaseRequest", dataType = "string", paramType = "query", value = "구매하기요청(PROD:딜(상품상세), CART:장바구니)", defaultValue = "CART")
        , @ApiImplicitParam(name = "dealYn", dataType = "string", paramType = "query", value = "딜여부(Y:딜상세접근,N:상품상세접근)", defaultValue = "N")
        , @ApiImplicitParam(name = "cartPathNo", dataType = "long", paramType = "query", value = "장바구니통로번호", defaultValue = "0")
    })
    @GetMapping(value = "/selectOrderSheet")
    public ResponseObject<CartResponse> selectOrderSheet(
            @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid
            , @RequestHeader(value = WmpHeaderKey.CART_INFO, defaultValue = "") @ApiParam(value = "장바구니 정보 헤더") String cartHeaderStr
            , @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) @ApiParam(value = "제휴 정보 헤더") String affiliateHeaderStr
            , @RequestHeader(value = WmpHeaderKey.MOBILE_APP_VERSION, required = false) @ApiParam(value = "모바일 앱의 OS 버전 정보") String appOsVersion
            , @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, defaultValue = "UNKNOWN") @ApiParam(value = "user agent 정보") UserAgentType userAgentType
            , @RequestParam(name = "selectionYn", defaultValue = "N") String selectionYn
            , @RequestParam(name = "purchaseRequest", defaultValue = "CART") String purchaseRequest
            , @RequestParam(name = "dealYn", defaultValue = "N") String dealYn
            , @RequestParam(name = "cartPathNo", defaultValue = "0") Long cartPathNo
            , @RequestParam(name = "directChannelId", defaultValue = "") String directChannelId
            , HttpServletRequest request) throws Exception {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        Long affiliateCd = affiliateHeader != null ? affiliateHeader.getChannelId() : null;
        String wmpAppName = OrderUtils.getWmpAppName(request);

        if (mid > 0 && cartHeader.getCartNo() == 0) {
            log.warn("CART_NO IS EMPTY ... mid={}, userAgent={}", mid, userAgentType);
        }
        Cart cart = Cart.create(cartHeader.getCartNo(), mid, cartHeader.getSessionId(), selectionYn, affiliateCd, purchaseRequest, cartPathNo);

        log.info(ORDER_SHEET_INFO, ">>> 주문서 진입 & 최초 조회 START directChannelId : {}", directChannelId);

        OrderSheetRequest orderSheetRequest = new OrderSheetRequest();
        orderSheetRequest.setCart(cart);
        orderSheetRequest.setUserAgentType(userAgentType);
        orderSheetRequest.setAppOsVersion(appOsVersion);
        orderSheetRequest.setAppName(wmpAppName);
        orderSheetRequest.setDirectChannelId(directChannelId);

        CartResponse response = orderSheetService.selectOrderSheet(orderSheetRequest);
        log.info(ORDER_SHEET_INFO, ">>> 주문서 진입 및 최초조회 END - userAgentType Info : {}", userAgentType);

        return ResourceConverter.toResponseObject(response);
    }

    /**
     * 환불계좌 유효성 체크
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = OrderPaymentResponse.class)
    })
    @PostMapping("/checkValidBankAccount")
    public ResponseObject<OrderPaymentResponse> checkValidBankAccount(@RequestBody BankAccountVerifyParam bankAccountVerifyParam) throws Exception {
        return ResourceConverter.toResponseObject(orderPaymentService.checkValidBankAccount(bankAccountVerifyParam));
    }
}
