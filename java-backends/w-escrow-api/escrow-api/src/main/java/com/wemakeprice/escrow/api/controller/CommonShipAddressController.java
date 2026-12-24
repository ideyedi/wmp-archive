package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.common.CommonShipAddressService;
import com.wemakeprice.escrow.common.dto.common.ShipAddressDto;
import com.wemakeprice.escrow.common.dto.common.ShipAddressResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/common")
@Api(description = "공통 배송지 API")
public class CommonShipAddressController {

    @Autowired
    private CommonShipAddressService commonShipAddressService;

    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = ShipAddressResponse.class)
    })
    @ApiOperation(value = "배송지 조회 리스트")
    @GetMapping(value="/shipAddresses")
    public ResponseObject selectShipAddresses(
            @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid) throws Exception {

        return ResourceConverter.toResponseObject(commonShipAddressService.getShipAddresses(mid));
    }

    @ApiOperation(value = "배송지-추가(X)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = Long.class)
    })
    @PostMapping(value="/shipAddress")
    public ResponseObject createShipAddress(
            @RequestHeader(value = WmpHeaderKey.MID, required = true, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid,
            @RequestBody ShipAddressDto shipAddressDto) {

        return ResourceConverter.toResponseObject(commonShipAddressService.createShipAddress(mid, shipAddressDto));
    }

    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = String.class)
    })
    @ApiOperation(value = "배송지역 유형 조회 - 배송지목록 배송지 선택시 호출")
    @GetMapping(value="/getShipAreaType")
    public ResponseObject getShipAreaType(@RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid,
                                          @RequestParam(name="zipcode", defaultValue = "0") String zipcode) {
        return ResourceConverter.toResponseObject(commonShipAddressService.getShipAreaType(mid, zipcode));
    }
}
