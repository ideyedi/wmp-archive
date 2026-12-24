package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.auth.AuthService;
import com.wemakeprice.escrow.common.dto.certicate.Certicate;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by hoons on 2017. 7. 27..
 */
@RestController
@RequestMapping("/auth")
@Api(description = "본인인증 관리")
public class AuthController {
    @Autowired
    AuthService authService;

    /**
     * 본인인증 성공토큰으로 본인인증 User정보를 가져온다
     * @param certicate
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = Certicate.class)
    })
    @ApiOperation(value = "본인인증 성공토큰으로 본인인증 User정보를 가져온다")
    @GetMapping("/getUser")
    public ResponseObject getUser(@ApiParam Certicate certicate) throws Exception{
        return ResourceConverter.toResponseObject(authService.getUser(certicate));
    }

    /**
     * 본인인증 성공토큰으로 정상적인 본인인증 여부 검증
     * @param certicate
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = boolean.class)
    })
    @ApiOperation(value = "본인인증 성공토큰으로 정상적인 본인인증 여부 검증")
    @GetMapping("/verifySuccessToken")
    public ResponseObject verifySuccessToken(@ApiParam Certicate certicate) throws Exception{
        return ResourceConverter.toResponseObject(authService.verifySuccessToken(certicate));
    }

    /**
     * 본인인증 성공토큰으로 본인인증 업데이트
     * @param certicate
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = Certicate.class)
    })
    @ApiOperation(value = "본인인증 성공토큰으로 정상적인 본인인증 여부 검증")
    @GetMapping("/firstBuyingCase")
    public ResponseObject firstBuyingCase(@ApiParam Certicate certicate) throws Exception{
        return ResourceConverter.toResponseObject(authService.firstBuyingCase(certicate));
    }
}
