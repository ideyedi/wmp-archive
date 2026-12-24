package com.wemakeprice.order.api.v1.create;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.ORDER_CREATE_ERROR_5254;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/create")
public class OrderCreateRestController {

    private final OrderCreatePreValidator validator;

    @PostMapping(value = "validate")
    public ValidationResponse validate(
            @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, required = false, defaultValue = "0") Long mid
            ,@ApiParam(value = "플랫폼 정보") @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) UserAgentType userAgentType
            ,@ApiParam(value = "client user-agent") @RequestHeader(value = WmpHeaderKey.USER_AGENT, required = false) String userAgentStr
            ,@ApiParam(value = "장바구니 정보 헤더") @RequestHeader(value = WmpHeaderKey.CART_INFO, required = false) String cartHeaderStr
            ,@ApiParam(value = "제휴 정보 헤더") @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) String affiliateHeaderStr
            ,@RequestBody PaymentOrder paymentOrder) {

        log.info("validate order create ... mid={}, cartPathNo={}", mid, paymentOrder.getCartPathSeed().getCartPathNo());

        // 제휴채널 저장
        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        if (affiliateHeader != null) {
            paymentOrder.setAffiliateCd(affiliateHeader.getChannelId());
        }

        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(userAgentStr);

        paymentOrder.setUserAgentType(userAgentType);
        paymentOrder.setCartHeader(WmpHeaders.getCart(cartHeaderStr));
        paymentOrder.setUserDeviceOsType(userDeviceInfo.getUserDeviceOsType());

        try {
            validator.validate(paymentOrder, mid);

        } catch (InvalidRequestParameterException e) {
            // todo - 현금영수증 요청번호 누락 수정 이후 제거
            log.info("Fail validate order creating :: {}", paymentOrder, e);
            log.info(e.getMessage(), e);
            return ValidationResponse.fail(e.getEscrowApiResult().getResultCode(), e.getMessage());
        } catch (Exception e) {
            // todo - 현금영수증 요청번호 누락 수정 이후 제거
            log.info("Fail validate order creating :: {}", paymentOrder, e);
            log.error(e.getMessage(), e);
            return ValidationResponse.fail(ORDER_CREATE_ERROR_5254.getMessage());
        }
        return ValidationResponse.success();
    }
}
