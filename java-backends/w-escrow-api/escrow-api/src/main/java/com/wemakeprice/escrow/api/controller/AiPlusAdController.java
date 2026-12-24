package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.ad.AiPlusAdService;
import com.wemakeprice.escrow.common.EscrowHeaderKey;
import com.wemakeprice.escrow.common.dto.ad.CartRecommendRequest;
import com.wemakeprice.escrow.common.dto.ad.CartRecommendResponse;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "장바구니/주문 영역 AI-Plus API")
@RequiredArgsConstructor
@RequestMapping("/ad/ai-plus")
@RestController
public class AiPlusAdController {

    private final AiPlusAdService aiPlusAdService;


    @ApiOperation(value = "장바구니 영역 AI-Plus 추천상품 조회")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = CartRecommendResponse.class)
    })
    @GetMapping("/cart/recommends")
    public ResponseObject<CartRecommendResponse> selectCartRecommendDeals(
            @ApiParam(value = "setGM") @RequestHeader(value = EscrowHeaderKey.SET_GM, defaultValue = "") String setGM
            , @ApiParam(value = "User Agent") @RequestHeader(value = WmpHeaderKey.USER_AGENT, defaultValue = "") String userAgentStr
            , @ApiParam(value = "모바일 앱 버전") @RequestHeader(value = WmpHeaderKey.MOBILE_APP_VERSION, required = false) String appVersion
            , CartRecommendRequest request) {

        request.setHeaderParams(setGM, userAgentStr, appVersion);

        CartRecommendResponse response = aiPlusAdService.getCartRecommendDeals(request);

        return ResourceConverter.toResponseObject(response);
    }
}
