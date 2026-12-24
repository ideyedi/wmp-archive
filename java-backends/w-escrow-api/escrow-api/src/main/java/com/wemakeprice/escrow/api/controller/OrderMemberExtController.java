package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.order.OrderMemberExtService;
import com.wemakeprice.escrow.common.dto.order.OrderMemberExtInfo;
import com.wemakeprice.green.web.client.ResourceConverter;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order/member")
@Api(description = "주문 회원 확장 정보")
@Slf4j
public class OrderMemberExtController {

    @Autowired
    private OrderMemberExtService orderMemberExtService;

    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = Integer.class)
    })
    @ApiOperation(value = "주문 회원 확장 정보 저장")
    @PostMapping(value = "/create/orderMemberExt")
    public ResponseObject createOrderMemberExtInfo(@RequestBody OrderMemberExtInfo orderMemberExtInfo) throws Exception {

        return ResourceConverter.toResponseObject(orderMemberExtService.createOrderMemberExtInfo(orderMemberExtInfo));
    }

    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = OrderMemberExtInfo.class)
    })
    @ApiOperation(value = "주문 회원 확장 정보 조회")
    @GetMapping("/get/orderMemberExt")
    public ResponseObject getOrderMemberExtInfo(@RequestHeader(value = WmpHeaderKey.MID, required = false, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid) throws Exception {

        return ResourceConverter.toResponseObject(orderMemberExtService.getOrderMemberExtInfo(mid));
    }
}
