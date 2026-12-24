package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.api.util.RequestUtils;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.order.adaptor.v1.ordersheet.app.AppInfo;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.OrderSheetPaymentRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.OrderSheetPaymentResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Api(tags = "주문서 결제 조회 API")
@RequestMapping("/v1/ordersheet/payment")
@RequiredArgsConstructor
@RestController
public class OrderSheetPaymentFindController {

    private final OrderSheetPaymentFinder orderSheetPaymentFinder;

    @ApiOperation(value = "주문서 결제 조회")
    @PostMapping("")
    public OrderSheetPaymentResponse findPayment(
            @ApiParam(value = "플랫폼 정보") @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) UserAgentType userAgentType
            , @ApiParam(value = "client user-agent") @RequestHeader(value = WmpHeaderKey.USER_AGENT, required = false) String userAgentStr
            , @ApiParam(value = "제휴 정보 헤더") @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) String affiliateHeaderStr
            , @ApiParam(value = "모바일 앱의 OS 버전 정보") @RequestHeader(value = WmpHeaderKey.MOBILE_APP_VERSION, required = false) String appOsVersion
            , @RequestBody OrderSheetPaymentRequest paymentRequest, HttpServletRequest request) throws Exception {

        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(userAgentStr);
        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        Long affiliateCd = affiliateHeader != null ? affiliateHeader.getChannelId() : null;
        String wmpAppName = OrderUtils.getWmpAppName(request);
        String appVersion = RequestUtils.getAppVersion(request);

        paymentRequest.setChannelId(affiliateCd);
        paymentRequest.setAppVersion(appVersion);
        paymentRequest.setAppInfo(AppInfo.builder()
                .wmpAppName(wmpAppName)
                .reviewAppKind(AppPlatformUtils.getAppPlatform().getDecideReviewAppKind())
                .userAgentType(userAgentType)
                .affiliateCd(affiliateCd)
                .userDeviceOsType(userDeviceInfo.getUserDeviceOsType())
                .appOsVersion(appOsVersion)
                .build());

        return orderSheetPaymentFinder.find(paymentRequest, userAgentStr);
    }
}
