package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.admin.CardFreeInterestService;
import com.wemakeprice.escrow.common.dto.admin.CardFreeInterest;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.HttpStatus.OK;

/**
 * Created by we on 2017- 2- 14.
 */
@RestController
@Slf4j
@RequestMapping("/card/free")
@Api(description = "무이자할부 관련 API")
public class CardFreeInterestControlller {

    @Autowired
    private CardFreeInterestService cardFreeInterestService;

    /**
     * 무이자할부 정보 조회
     */
    @ApiOperation(value = "무이자할부 정보 조회")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CardFreeInterest.class)
    })
    @ApiImplicitParams({
            @ApiImplicitParam(name = "regDate", required = false, dataType = "string", paramType = "query", value = "등록일자")
    })
    @GetMapping(value="/selectCardFreeInterest")
    public ResponseObject<List<CardFreeInterest>> selectCardFreeInterest(
            @RequestParam(name="regDate", required = false, defaultValue = "") String regDate) throws Exception {
        UserAgentType userAgentType = WmpHeaders.getUserAgentType();
        return ResourceConverter.toResponseObject(cardFreeInterestService.selectCardFreeInterest(regDate,userAgentType), OK);
    }

    /**
     * 특정 카드사 무이자할부개월수 조회
     */
    @ApiOperation(value = "특정 카드사 무이자할부개월수 조회")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CardFreeInterest.class)
    })
    @ApiImplicitParams({
            @ApiImplicitParam(name = "methodCd", required = true, dataType = "string", paramType = "query", value = "카드사코드")
    })
    @GetMapping(value="/selectAppointCardFreeInterset")
    public ResponseObject<CardFreeInterest> selectAppointCardFreeInterset(
            @RequestParam(name="methodCd", required = false, defaultValue = "") String methodCd) throws Exception {
        return ResourceConverter.toResponseObject(cardFreeInterestService.selectAppointCardFreeInterest(methodCd), OK);
    }

}
