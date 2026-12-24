package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.order.OrderProcessingService;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrderReturn;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResponse;
import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by hoons on 2017. 5. 11..
 */
@Api(tags = "주문 생성")
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/order")
@RestController
public class OrderProcessingController {

    private final OrderProcessingService orderProcessingService;

    /**
     * 주문 insert 및 payment server request
     */
    @PostMapping("/production")
    @ApiOperation(value = "주문 생성(X)", response = PaymentOrderReturn.class)
    public ResponseObject<PaymentOrderReturn> paymentProduction(@RequestBody @NotNull PaymentOrder paymentOrder
            , @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, required = false, defaultValue = "0") Long mid
            , @ApiParam(value = "플랫폼 정보") @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) UserAgentType userAgentType
            , @ApiParam(value = "client user-agent") @RequestHeader(value = WmpHeaderKey.USER_AGENT, required = false) String userAgentStr
            , @ApiParam(value = "장바구니 정보 헤더") @RequestHeader(value = WmpHeaderKey.CART_INFO, required = false) String cartHeaderStr
            , @ApiParam(value = "제휴 정보 헤더") @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) String affiliateHeaderStr
            , @ApiParam(value = "제휴 매출코드 헤더") @RequestHeader(value = WmpHeaderKey.AFFILIATE_EXTRA_NO, required = false) String affiliateExtraNo
            , HttpServletRequest request) throws Exception {

        MDC.put("escrow-api.orderCreateVersion", String.valueOf(paymentOrder.getVersion()));

        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(userAgentStr);
        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr); // 장바구니 Header
        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr); // 제휴채널
        Long affiliateCd = affiliateHeader != null ? affiliateHeader.getChannelId() : null;

        paymentOrder.setUserAgentType(userAgentType);
        paymentOrder.setUserDeviceOsType(userDeviceInfo.getUserDeviceOsType());
        paymentOrder.setCartHeader(cartHeader);
        paymentOrder.setAffiliateCd(affiliateCd);
        paymentOrder.setAffiliateExtraNo(affiliateExtraNo); // 제휴 매출코드 저장 : 필수값 아님

        if (paymentOrder.getPurchase() != null) {
            paymentOrder.getPurchase().setRequestIp(EscrowStringUtils.NVL(WmpHeaders.getClientIp(request))); // 사용자 IP 저장
        }

        PaymentOrderReturn paymentOrderReturn = orderProcessingService.create(paymentOrder, mid);
        return ResourceConverter.toResponseObject(paymentOrderReturn);
    }

    /**
     * 회원 구매제한여부 상태 조회
     */
    @ApiOperation(value = "구매제한 상태 조회")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = BlackUserInfo.class)
        , @ApiResponse(code = 500, message = "Internal Server Error", response = EscrowApiResponse.class)
    })
    @GetMapping("/checkBlacklist")
    public ResponseObject<BlackUserInfo> checkBlackList(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid) {

        BlackUserInfo blackUserInfo = orderProcessingService.getBlackUserInfo(mid);
        return ResourceConverter.toResponseObject(blackUserInfo);
    }
}
