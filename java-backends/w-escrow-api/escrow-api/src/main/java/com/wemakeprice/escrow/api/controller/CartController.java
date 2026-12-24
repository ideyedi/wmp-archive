package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.cart.CartSaveService;
import com.wemakeprice.escrow.api.service.cart.CartService;
import com.wemakeprice.escrow.api.service.slave.cart.CartSlaveService;
import com.wemakeprice.escrow.common.dto.cart.CartDelete;
import com.wemakeprice.escrow.common.dto.cart.CartOptionParam;
import com.wemakeprice.escrow.common.dto.cart.CartOptionResponse;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import com.wemakeprice.escrow.common.dto.cart.CartSaveByOrderNoRequest;
import com.wemakeprice.escrow.common.dto.cart.CartSaveByPurchaseNoRequest;
import com.wemakeprice.escrow.common.dto.cart.CartSaveResponse;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.cart.JsonOptionResponse;
import com.wemakeprice.escrow.common.dto.cart.RebuyInfo;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResponse;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "장바구니 API")
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/cart")
@RestController
public class CartController {

    private final CartService cartService;
    private final CartSaveService cartSaveService;
    private final CartSlaveService cartSlaveService;


    /**
     * @deprecated - Use CartController.save (enuri 제휴업체에서 호출 중)
     * 상품상세 장바구니 저장
     */
    @Deprecated
    @ApiOperation(value = "상품상세-장바구니-저장(X)")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
        , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @PostMapping(value = "/saveProdCart")
    public ResponseObject<CartSaveResponse> saveProdCart(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 헤더 정보", defaultValue = "{\"cartNo\":58,\"sessionId\":\"mid73742723\",\"cartQty\":3}") @RequestHeader(value = WmpHeaderKey.CART_INFO) String cartHeaderStr
            , @ApiParam(value = "user agent type", defaultValue = "PC") @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) String agentType
            , @RequestBody DealCartSave dealCartSave) throws Exception {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);

        dealCartSave.setMid(mid);
        dealCartSave.setCartNo(cartHeader.getCartNo());
        dealCartSave.setSessionId(cartHeader.getSessionId());

        if (mid > 0 && cartHeader.getCartNo() == 0) {
            log.warn("CART_NO IS EMPTY ... agentType={}, mid={}, cartHeaderStr={}", agentType, (mid + ""), cartHeaderStr);
            Long cartNo = cartSlaveService.getCartNo(mid, "");
            dealCartSave.setCartNo(cartNo);
        }

        CartSaveResponse response = cartSaveService.saveProdCart(dealCartSave, agentType);
        return ResourceConverter.toResponseObject(response);
    }

    /**
     * 장바구니 삭제
     */
    @ApiOperation(value = "장바구니-삭제(X)")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
        , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @PostMapping(value = "/deleteCart")
    public ResponseObject<CartSaveResponse> deleteCart(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 정보 헤더")  @RequestHeader(value = WmpHeaderKey.CART_INFO) String cartHeaderStr
            , @RequestBody CartDelete cartDelete) {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        cartDelete.setMid(mid);
        cartDelete.setCartNo(cartHeader.getCartNo());
        cartDelete.setSessionId(cartHeader.getSessionId());

        CartSaveResponse response = cartSaveService.deleteCart(cartDelete);
        return ResourceConverter.toResponseObject(response);
    }

    /**
     * 장바구니 상품삭제
     */
    @ApiOperation(value = "장바구니-상품삭제(X)")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
        , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @PostMapping(value = "/deleteCartProd")
    public ResponseObject<CartSaveResponse> deleteCartProd(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 정보 헤더") @RequestHeader(value = WmpHeaderKey.CART_INFO) String cartHeaderStr
            , @RequestBody CartDelete cartDelete) {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        cartDelete.setMid(mid);
        cartDelete.setCartNo(cartHeader.getCartNo());
        cartDelete.setSessionId(cartHeader.getSessionId());

        CartSaveResponse response = cartSaveService.deleteCartProd(cartDelete);
        return ResourceConverter.toResponseObject(response);
    }

    /**
     * 장바구니 리스트 삭제
     */
    @ApiOperation(value = "장바구니-리스트삭제(X)")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
        , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @PostMapping(value = "/deleteCartSoldOut")
    public ResponseObject<CartSaveResponse> deleteCartSoldOut(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 정보 헤더") @RequestHeader(value = WmpHeaderKey.CART_INFO) String cartHeaderStr
            , @RequestBody CartDelete cartDelete) {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        cartDelete.setMid(mid);
        cartDelete.setCartNo(cartHeader.getCartNo());
        cartDelete.setSessionId(cartHeader.getSessionId());

        CartSaveResponse response = cartSaveService.deleteCartSoldOut(cartDelete);
        return ResourceConverter.toResponseObject(response);
    }

    /**
     * 장바구니 구매하기
     */
    @ApiOperation(value = "장바구니-구매하기(X)")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartSave.class)
        , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @PostMapping(value = "/updateCartSelection")
    public ResponseObject<Long> updateCartSelection(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, required = false, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 정보 헤더") @RequestHeader(value = WmpHeaderKey.CART_INFO, required = false) String cartHeaderStr
            , @RequestBody CartSave cartSave) {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        cartSave.setMid(mid);
        cartSave.setCartNo(cartHeader.getCartNo());
        cartSave.setSessionId(cartHeader.getSessionId());

        Long response = cartSaveService.updateCartSelectionNew(cartSave);
        return ResourceConverter.toResponseObject(response);
    }

    /**
     * 장바구니 옵션수정 조회
     */
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartOptionResponse.class)
    })
    @ApiOperation(value = "장바구니-옵션수정(X)")
    @PostMapping(value = "/selectOption")
    public ResponseObject<CartOptionResponse> selectOption(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 정보 헤더") @RequestHeader(value = WmpHeaderKey.CART_INFO, defaultValue = "") String cartHeaderStr
            , @ApiParam(value = "user agent type", defaultValue = "PC") @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) String agentType
            , @RequestBody CartOptionParam cartOptionParam) {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        cartOptionParam.setMid(mid);
        cartOptionParam.setCartNo(cartHeader.getCartNo());
        cartOptionParam.setSessionId(cartHeader.getSessionId());

        CartOptionResponse response = cartService.selectOption(cartOptionParam, agentType);
        return ResourceConverter.toResponseObject(response);
    }

    /**
     * 장바구니 옵션수정 Json 조회
     */
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = JsonOptionResponse.class)
    })
    @ApiOperation(value = "장바구니-옵션수정(Json)(X)")
    @PostMapping(value = "/selectJsonOption")
    public ResponseObject<JsonOptionResponse> selectJsonOption(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 정보 헤더") @RequestHeader(value = WmpHeaderKey.CART_INFO, defaultValue = "") String cartHeaderStr
            , @ApiParam(value = "user agent type", defaultValue = "PC")  @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) String agentType
            , @RequestBody CartOptionParam cartOptionParam) {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        cartOptionParam.setMid(mid);
        cartOptionParam.setCartNo(cartHeader.getCartNo());
        cartOptionParam.setSessionId(cartHeader.getSessionId());

        JsonOptionResponse response = cartService.selectJsonOption(cartOptionParam, agentType);
        return ResourceConverter.toResponseObject(response);
    }


    /**
     * 마이페이지 재구매 버튼으로 주문서 진입 요청
     * 호출페이지 : 마이페이지
     */
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
        , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @ApiOperation(value = "마이페이지 재구매 버튼으로 주문서 진입 요청")
    @PostMapping(value = "/getCartPathNoForRebuy")
    public ResponseObject<CartSaveResponse> getCartPathNoForRebuy(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 정보 헤더") @RequestHeader(value = WmpHeaderKey.CART_INFO, defaultValue = "") String cartHeaderStr
            , @ApiParam(value = "user agent type", defaultValue = "PC") @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) String agentType
            , @RequestBody RebuyInfo rebuyInfo) {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);

        DealCartSave dealCartSave = new DealCartSave();
        dealCartSave.setMid(mid);
        dealCartSave.setCartNo(cartHeader.getCartNo());
        dealCartSave.setSessionId(cartHeader.getSessionId());

        CartSaveResponse response = cartSaveService.getCartPathNoForReBuy(dealCartSave, agentType, rebuyInfo.getOrderNo());
        return ResourceConverter.toResponseObject(response);
    }

    /**
     * 장바구니 옵션 수량 변경
     */
    @ApiOperation(value = "상품상세-장바구니-장바구니 옵션 수량 변경")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
            , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @PostMapping(value = "/setCartStockCount")
    public ResponseObject<CartSaveResponse> setCartStockCount(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 정보 헤더") @RequestHeader(value = WmpHeaderKey.CART_INFO) String cartHeaderStr
            , @RequestBody CartOptionSave cartOptionSave) {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        cartOptionSave.setMid(mid);
        cartOptionSave.setSessionId(cartHeader.getSessionId());

        CartSaveResponse response = cartSaveService.setCartStockCount(cartHeader.getCartNo(), cartOptionSave);
        return ResourceConverter.toResponseObject(response);
    }

    @ApiOperation(value = "장바구니 저장 By 주문번호")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
        , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @PostMapping(value = "/saveByOrderNo")
    public ResponseObject<CartSaveResponse> saveByOrderNo(
        @ApiParam(value = "유저 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
        , @ApiParam(value = "장바구니 헤더 정보", defaultValue = "{\"cartNo\":58,\"sessionId\":\"mid73742723\",\"cartQty\":3}") @RequestHeader(value = WmpHeaderKey.CART_INFO) String cartHeaderStr
        , @RequestBody CartSaveByOrderNoRequest request) throws Exception {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        CartSaveResponse response = cartSaveService.saveByOrderNo(mid, cartHeader, request);

        return ResourceConverter.toResponseObject(response);
    }

    @ApiOperation(value = "장바구니 저장 By 구매번호")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
        , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @PostMapping(value = "/saveByPurchaseNo")
    public ResponseObject<CartSaveResponse> saveByPurchaseNo(
        @ApiParam(value = "유저 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
        , @ApiParam(value = "장바구니 헤더 정보", defaultValue = "{\"cartNo\":58,\"sessionId\":\"mid73742723\",\"cartQty\":3}") @RequestHeader(value = WmpHeaderKey.CART_INFO) String cartHeaderStr
        , @RequestBody CartSaveByPurchaseNoRequest request) throws Exception {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        CartSaveResponse response = cartSaveService.saveByPurchaseNo(mid, cartHeader, request);

        return ResourceConverter.toResponseObject(response);
    }
}
