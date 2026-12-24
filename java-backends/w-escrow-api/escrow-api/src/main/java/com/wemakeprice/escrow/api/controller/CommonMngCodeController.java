package com.wemakeprice.escrow.api.controller;


import com.wemakeprice.escrow.api.service.common.CommonMngCodeService;
import com.wemakeprice.escrow.common.dto.common.MngCode;
import com.wemakeprice.escrow.common.dto.common.MngCodeResponse;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 공통 컨트롤러
 */

@RestController
@Slf4j
@Api(description = "공통코드 찾기")
public class CommonMngCodeController {

    @Autowired
    private CommonMngCodeService commonMngCodeService;

    /**
     * 공통코드로 찾기
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "공통코드로 찾기")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = MngCode.class)
    })
    @PostMapping(value="/common/selectMngCodeByGmcCd")
    public ResponseObject selectMngCodeByGmcCd(
            @RequestBody MngCode mngCode) throws Exception {
        return ResourceConverter.toResponseObject(commonMngCodeService.selectMngCodeByGmcCd(mngCode));
    }

    /**
     * 공통코드 리스트로 찾기
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "공통코드 리스트로 찾기")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = MngCode.class)
    })
    @PostMapping(value="/common/selectMngCodeByGmcCdList")
    public ResponseObject selectMngCodeByGmcCdList(
            @RequestBody MngCodeResponse mngCodeResponse) throws Exception {
        return ResourceConverter.toResponseObject(commonMngCodeService.selectMngCodeByGmcCdList(mngCodeResponse));
    }

    /**
     * 상세코드로 찾기
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "상세코드로 찾기")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = MngCode.class)
    })
    @PostMapping(value="/common/selectMngCodeByMcCd")
    public ResponseObject selectMngCodeByMcCd(
            @RequestBody MngCode mngCode) throws Exception {
        return ResourceConverter.toResponseObject(commonMngCodeService.selectMngCodeByMcCd(mngCode));
    }
}
