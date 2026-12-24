package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.common.CommonMngCodeService;
import com.wemakeprice.escrow.common.dto.common.MngCode;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.model.ResponseObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RealPaymentUserController {

    @Autowired
    private CommonMngCodeService commonMngCodeService;

    @PostMapping(value = "/realPaymentUser")
    public ResponseObject getRealPaymentUser(@RequestBody MngCode mngCode) throws Exception{
        return ResourceConverter.toResponseObject(commonMngCodeService.selectMngCodeByGmcCd(mngCode));
    }
}