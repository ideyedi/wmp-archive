package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.mapper.order.OrderCompleteMapper;
import com.wemakeprice.escrow.api.service.orderComplete.OrderCompleteService;
import com.wemakeprice.escrow.common.dto.order.complete.OrderCompleteResponse;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResponse;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import javax.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by we on 2017- 2- 14.
 */
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/order")
@Api(description = "주문완료-API")
public class OrderCompleteController {

    private final OrderCompleteService orderCompleteService;

    /**
     *  주문완료 조회
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = OrderCompleteMapper.class)
    })
    @ApiOperation(value = "주문완료-조회")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "shipAddrNo", required = true, dataType = "long", paramType = "query", value = "배송지번호", defaultValue = "1304")
            ,@ApiImplicitParam(name = "purchaseNo", required = true, dataType = "long", paramType = "query", value = "구매번호", defaultValue = "553")
    })
    @GetMapping(value="/selectOrderComplete")
    public ResponseEntity<EscrowApiResponse<OrderCompleteResponse>> selectOrderComplete(
            @RequestHeader(value = WmpHeaderKey.MID, required = false, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid
            , @RequestHeader(value = WmpHeaderKey.NON_USER_INFO, required = false) @ApiParam(value = "비회원 로그인 정보", defaultValue = "") String nonUserStr
            , @RequestHeader(value = WmpHeaderKey.USER_AGENT_TYPE, required = false) @ApiParam(value = "플랫폼 정보", defaultValue = "") UserAgentType userAgent
            , @RequestHeader(value = WmpHeaderKey.USER_AGENT, required = false) @ApiParam(value = "client user-agent", defaultValue = "") String userAgentStr
            , @RequestParam(name = "shipAddrNo") long shipAddrNo, @RequestParam(name="purchaseNo") long purchaseNo
            , HttpServletRequest httpRequest) throws Exception {

        if (WmpHeaders.isNonUser(httpRequest)) {
            mid = WmpHeaders.getNonUser(nonUserStr).getMid();
        }

        UserDeviceOsType userDeviceOs = WmpUserDeviceParserUtils.parse(userAgentStr).getUserDeviceOsType();
        OrderCompleteResponse orderComplete = orderCompleteService.selectOrderComplete(shipAddrNo, purchaseNo, mid, userAgent.toString(), userDeviceOs.toString());
        return EscrowApiResponseHelper.responseApi(orderComplete, HttpStatus.OK);
    }
}
