package com.wemakeprice.escrow.api.controller.v1;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50309;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.cart.CartSaveService;
import com.wemakeprice.escrow.api.service.cart.CartService;
import com.wemakeprice.escrow.common.dto.cart.Cart.CartType;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.CartResponse;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import com.wemakeprice.escrow.common.dto.cart.CartSaveResponse;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.cart.SaveCartDto;
import com.wemakeprice.escrow.common.dto.cart.SearchType;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResponse;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import javax.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/cart/v1")
@RestController("CartControllerV1")
public class CartController {

    private final CartService cartService;
    private final CartSaveService cartSaveService;


    @ApiOperation(value = "장바구니 담기")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
        , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @PostMapping(value = "/save")
    public ResponseObject<CartSaveResponse> save(
            @ApiParam(value = "유저 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 헤더 정보", defaultValue = "{\"cartNo\":58,\"sessionId\":\"mid73742723\",\"cartQty\":3}") @RequestHeader(value = WmpHeaderKey.CART_INFO) String cartHeaderStr
            , @ApiParam(value = "user agent type") @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) String agentType
            , @RequestBody SaveCartDto saveCartDto) throws Exception {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);

        DealCartSave dealCartSave = DealCartSave.create("N", saveCartDto.getDealNo(), saveCartDto.getBranchId(), saveCartDto.getProdCartSave());
        dealCartSave.setMid(mid);
        dealCartSave.setCartNo(cartHeader.getCartNo());
        dealCartSave.setSessionId(cartHeader.getSessionId());

        return ResourceConverter.toResponseObject(cartSaveService.saveProdCart(dealCartSave, agentType));
    }

    @ApiOperation(value = "장바구니 옵션변경")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
    })
    @PostMapping(value = "/option")
    public ResponseObject<CartSaveResponse> saveCart(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 정보 헤더") @RequestHeader(value = WmpHeaderKey.CART_INFO) String cartHeaderStr
            , @RequestBody CartSave cartSave) {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        cartSave.setMid(mid);
        cartSave.setCartNo(cartHeader.getCartNo());
        cartSave.setSessionId(cartHeader.getSessionId());
        cartSave.setOptionSaveYn("Y");
        cartSave.setSelectionYn("N");
        return ResourceConverter.toResponseObject(cartSaveService.saveCart(cartSave));
    }

    @ApiOperation(value = "구매하기")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
        , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @PostMapping(value = "/purchase")
    public ResponseObject<CartSaveResponse> purchase(
            @ApiParam(value = "유저 mid", defaultValue = "0")  @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 헤더 정보", defaultValue = "{\"cartNo\":58,\"sessionId\":\"mid73742723\",\"cartQty\":3}") @RequestHeader(value = WmpHeaderKey.CART_INFO) String cartHeaderStr
            , @ApiParam(value = "user agent type") @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) String agentType
            , @RequestBody SaveCartDto saveCartDto) throws Exception {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);

        DealCartSave dealCartSave = DealCartSave.create("Y", saveCartDto.getDealNo(), saveCartDto.getBranchId(), saveCartDto.getProdCartSave());
        dealCartSave.setMid(mid);
        dealCartSave.setCartNo(cartHeader.getCartNo());
        dealCartSave.setSessionId(cartHeader.getSessionId());

        return ResourceConverter.toResponseObject(cartSaveService.saveProdCart(dealCartSave, agentType));
    }

    /**
     * 장바구니 조회
     */
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartResponse.class)
    })
    @ApiOperation(value = "상품 목록 조회")
    @GetMapping(value = "/products")
    public ResponseObject<CartResponse> selectCart(
            @ApiParam(value = "유저 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 정보 헤더") @RequestHeader(value = WmpHeaderKey.CART_INFO, defaultValue = "") String cartHeaderStr
            , @ApiParam(value = "제휴 정보 헤더") @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) String affiliateHeaderStr
            , @ApiParam(value = "user agent type", defaultValue = "PC") @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) String userAgentType
            , @ApiParam(value = "cartType", defaultValue = "NORMAL") @RequestParam(defaultValue = "NORMAL") CartType cartType
            , HttpServletRequest request) {

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        Assert.notNull(cartHeader, "장바구니 해더정보가 없습니다.");
        if (cartType == CartType.MART && mid <= 0) {
            throw new CartValidationException(CART_COMMON_VALIDATION_50309, CART_COMMON_VALIDATION_50309.getMessage());
        }

        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(WmpHeaders.getUserAgent(request));
        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        Long affiliateCd = affiliateHeader != null ? affiliateHeader.getChannelId() : null;

        CartRequest cartRequest = CartRequest.create(cartHeader.getCartNo(), mid, cartHeader.getSessionId()
            , "N", affiliateCd, userAgentType, userDeviceInfo, cartType, SearchType.CART);

        return ResourceConverter.toResponseObject(cartService.selectCart(cartRequest));
    }
}
