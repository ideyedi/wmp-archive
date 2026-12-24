package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.hybrid.HybridService;
import com.wemakeprice.escrow.common.dto.cart.CartSaveMerge;
import com.wemakeprice.escrow.common.dto.cart.CartSaveResponse;
import com.wemakeprice.escrow.common.dto.hybrid.HybridPurchase;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 융합에 제공하는 컨트롤러
 */

@RestController
@Slf4j
@Api(description = "융합제공 API(운영 API CUD 테스트 금지)(X)")
public class HybridController {

    @Autowired
    private HybridService hybridService;
    /**
     * history :
     * as-is : 융합 로그인(현재X)시 장바구니 비회원->회원 장바구니 Merge를 위해 불렸음
     * to-be : 레거시 화면의 장바구니 개수를 가져오기 위해 호출(회원)
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "융합 장바구니-장바구니 Header 정보 조회(Merge 수행하지 않음)(X)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CartSaveResponse.class)
    })
    @PostMapping(value="/external/cart/saveCartMerge")
    public ResponseObject selectCartHeaderForHybrid(@RequestBody CartSaveMerge cartSaveMerge) throws Exception {
        return ResourceConverter.toResponseObject(hybridService.selectCartHeaderForHybrid(cartSaveMerge));
    }

    /**
     * 융합관련 구매정보 제공
     */
    @ApiOperation(value = "융합 구매정보 제공")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = HybridPurchase.class)
    })
    @GetMapping(value="/hybrid/order/hybridOrderFinish")
    public ResponseObject hybridOrderFinish(
            @RequestParam(name="purchaseNo", required = true ) long purchaseNo
            ) throws Exception {
        return ResourceConverter.toResponseObject(hybridService.selectHybridOrderFinish(purchaseNo));
    }

    /**
     * APP내에서 딜/상품상세 상단에 보이는 장바구니 개수를 실시간으로 갱신하기 위해 장바구니 정보를 조회한다.
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CartHeader.class)
    })
    @ApiOperation(value = "고객-장바구니(번호,sessionId,갯수) 조회")
    @GetMapping(value="/hybrid/cart/selectCartCookieInfo")
    public ResponseObject<CartHeader> selectHybridCartCookieInfo(
            @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid,
            @RequestHeader(value = WmpHeaderKey.CART_INFO, defaultValue = "") @ApiParam(value = "장바구니 정보 헤더", defaultValue = "") String cartHeaderStr) throws Exception {

        if("".equals(cartHeaderStr)) { // cart 쿠키가 없으면
            return ResourceConverter.toResponseObject(new CartHeader());
        }

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        String sessionId = cartHeader.getSessionId();
        return ResourceConverter.toResponseObject(hybridService.selectHybridCartCookieInfo(mid,sessionId));
    }

}
