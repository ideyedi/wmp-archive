package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.bizmall.BizMallService;
import com.wemakeprice.escrow.common.dto.admin.MassEstimateOffer;
import com.wemakeprice.escrow.common.dto.bizmall.BulkQuoteRequest;
import com.wemakeprice.escrow.common.dto.bizmall.BulkQuoteResponse;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 비즈몰 컨트롤러
 */

@RestController
@Slf4j
@RequestMapping("/bizMall")
@Api(description = "비즈몰 API(운영 API CUD 테스트 금지)(X)")
public class BizMallController {

    @Autowired
    private BizMallService bizMallService;

    /**
     * 대량견적 신청정보 등록
     * @param massEstimateOffer
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = Integer.class)
    })
    @ApiOperation(value = "대량견적신청정보 등록")
    @PostMapping("/createMassEstimateOffer")
    public ResponseObject createMassEstimateOffer(@RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid,
                                                  @RequestBody MassEstimateOffer massEstimateOffer) throws Exception{
        return ResourceConverter.toResponseObject(bizMallService.createMassEstimateOffer(massEstimateOffer, mid));
    }

    /**
     * 대량견적신청 목록 조회
     * @return
     */
    @PostMapping("/bulkQuoteProducts")
    public ResponseObject<BulkQuoteResponse> bulkQuoteList(
            @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "유저 mid", defaultValue = "0") long mid,
            @RequestBody BulkQuoteRequest bulkQuoteRequest) throws Exception {
        bulkQuoteRequest.setMid(mid);
        return ResourceConverter.toResponseObject(bizMallService.getBulkQuoteProducts(bulkQuoteRequest));
    }
}