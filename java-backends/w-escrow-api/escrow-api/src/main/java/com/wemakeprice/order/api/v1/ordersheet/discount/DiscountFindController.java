package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/v1/ordersheet")
@Api(tags = {"주문서"})
@RequiredArgsConstructor
public class DiscountFindController {

    private final OrderSheetDiscountV1Finder orderSheetDiscountFinder;

    @ApiOperation(value = "할인 정보 조회")
    @PostMapping("/discount")
    public DiscountResponse find(
            @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid,
            @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) @ApiParam(value = "플랫폼 정보", defaultValue = "MWEB") UserAgentType userAgentType,
            @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) @ApiParam(value = "제휴 정보 헤더", defaultValue = "") String affiliateHeaderStr,
            @RequestBody @Valid DiscountRequest request) throws Exception {

        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        Long affiliateCd = affiliateHeader != null ? affiliateHeader.getChannelId() : null;

        request.setMid(mid);
        request.setUserAgentType(userAgentType);
        request.setAffiliateCd(affiliateCd);

        return orderSheetDiscountFinder.find(request);
    }
}
