package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.FindPaymentsRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.FindPaymentsResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.app.AppInfo;
import com.wemakeprice.order.api.v1.ordersheet.payment.app.AppInfoCreator;
import io.swagger.v3.oas.annotations.Operation;
import javax.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/ordersheet/payments")
public class OrderSheetPaymentController {

    private final OrderSheetPaymentService orderSheetPaymentService;
    private final AppInfoCreator appInfoCreator;

    /**
     * TODO: 결제수단 노출방식 개선 이후 API URL 을 payments 에서 payment 로 교체하기
     *       escrow-mobile 도 작업 필요
     */
    @Operation(description = "주문서 결제 조회 API", summary = "주문서 결제 조회")
    @PostMapping("")
    public FindPaymentsResponse findAllPayment(
            @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) UserAgentType userAgentType,
            @RequestHeader(value = WmpHeaderKey.USER_AGENT, required = false) String userAgentStr,
            @RequestHeader(value = WmpHeaderKey.MOBILE_APP_VERSION, required = false) String appOsVersion,
            @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) String affiliateHeaderStr,
            @RequestBody FindPaymentsRequest request,
            HttpServletRequest httpRequest) throws Exception {

        AppInfo appInfo = appInfoCreator.of(userAgentType, userAgentStr, appOsVersion, affiliateHeaderStr, httpRequest);
        return orderSheetPaymentService.findPayments(request, appInfo);
    }
}
