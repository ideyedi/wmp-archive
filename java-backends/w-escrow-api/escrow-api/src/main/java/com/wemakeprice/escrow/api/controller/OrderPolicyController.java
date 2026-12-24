package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.order.OrderPolicyService;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;
import com.wemakeprice.escrow.common.dto.order.RtnPg;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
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

/**
 * Created by hoons on 2017. 5. 11..
 */
@Slf4j
@Api(description = "주문 정책")
@RequiredArgsConstructor
@RestController
@RequestMapping("/order")
public class OrderPolicyController {

    private final OrderPolicyService orderPolicyService;

    @ApiOperation(value = "PG 분배 정책(By PaymentOrder)", response = PaymentPolicyMethodResponse.class, hidden = true)
    @PostMapping("/policy/getPgDivisionPolicy")
    public ResponseObject<RtnPg> getPgDivisionPolicy(@RequestBody PaymentOrder paymentOrder
            , @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) @ApiParam(value = "플랫폼 정보") UserAgentType userAgentType
            , @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) @ApiParam(value = "제휴 정보 헤더") String affiliateHeaderStr
            , @RequestHeader(value = WmpHeaderKey.MID, required = false, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid) {

        // 플랫폼정보 설정
        paymentOrder.setUserAgentType(userAgentType);
        //제휴채널 설정
        paymentOrder.setAffiliateCd(getAffiliateCd((affiliateHeaderStr)));

        RtnPg pgDivision = orderPolicyService.getPgDivisionPolicy(paymentOrder, mid);
        return ResourceConverter.toResponseObject(pgDivision);
    }

    private Long getAffiliateCd(String affiliateHeaderStr) {
        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        if (affiliateHeader != null)  {
            return affiliateHeader.getChannelId();
        }
        return null;
    }
}
