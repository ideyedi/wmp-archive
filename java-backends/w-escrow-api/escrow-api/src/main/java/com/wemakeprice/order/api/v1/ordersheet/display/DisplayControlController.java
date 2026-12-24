package com.wemakeprice.order.api.v1.ordersheet.display;

import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.order.adaptor.v1.ordersheet.display.OrderSheetDisplayControlRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.display.OrderSheetDisplayControlResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(description = "전시 설정 조회")
@RequiredArgsConstructor
@RequestMapping("/v1/display-control")
@RestController
public class DisplayControlController {

    private final OrderSheetDisplayControlFinder orderSheetDisplayControlFinder;

    @ApiOperation(value = "주문서 전시 조회")
    @PostMapping("/ordersheet")
    public OrderSheetDisplayControlResponse findDisplayControl(
            @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid
            , @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) @ApiParam(value = "플랫폼 정보", defaultValue = "MWEB") UserAgentType userAgentType
            , @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) @ApiParam(value = "제휴 정보 헤더", defaultValue = "") String affiliateHeaderStr
            , @RequestBody OrderSheetDisplayControlRequest request) {

        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        Long channelId = null;
        if (affiliateHeader != null) {
            channelId = affiliateHeader.getChannelId();
        }

        request.setMid(mid);
        request.setUserAgentType(userAgentType);
        request.setChannelId(channelId);
        return orderSheetDisplayControlFinder.find(request);
    }
}
