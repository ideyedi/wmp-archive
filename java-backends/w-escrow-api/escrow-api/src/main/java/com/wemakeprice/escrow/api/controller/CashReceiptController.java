package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.cashReceipt.CashReceiptService;
import com.wemakeprice.escrow.common.dto.admin.CashReceiptSetDto;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(description = "현금영수증 조회 api")
public class CashReceiptController {
    @Autowired
    private CashReceiptService cashReceiptService;

    /**
     * 현금영수증 발급 리스트 조회
     */
    @PostMapping("/cashReceipt/getCashReceiptCompleteList")
    public ResponseObject getCashReceiptCompleteList(@RequestBody CashReceiptSetDto cashReceiptSetDto) throws Exception{
        return ResourceConverter.toResponseObject(cashReceiptService.getCashReceiptList(cashReceiptSetDto));
    }
}