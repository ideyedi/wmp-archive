package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.cashReceipt.CashReceiptPartnerService;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptDetailSetDto;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptSetDto;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/partner")
@Api(description = "Partner 현금영수증 조회 api")
public class CashReceiptPartnerController {
    @Autowired
    private CashReceiptPartnerService cashReceiptPartnerService;

    /**
     * 파트너 web - 현금영수증 발급 리스트 조회
     */
    @PostMapping("/cashReceipt/getCashReceiptList")
    public ResponseObject getCashReceiptList(@RequestBody PartnerCashReceiptSetDto partnerCashReceiptSetDto) {
        return ResourceConverter.toResponseObject(cashReceiptPartnerService.getCashReceiptList(partnerCashReceiptSetDto));
    }

    /**
     * 파트너 web - 현금영수증 발급 상세 리스트 조회
     */
    @PostMapping("/cashReceipt/getCashReceiptDetailList")
    public ResponseObject getCashReceiptDetailList(@RequestBody PartnerCashReceiptDetailSetDto partnerCashReceiptDetailSetDto) {
        return ResourceConverter.toResponseObject(cashReceiptPartnerService.getCashReceiptDetailList(partnerCashReceiptDetailSetDto));
    }


    /**
     * 파트너 web - 현금영수증 발급 리스트 엑셀 조회
     */
    @PostMapping("/cashReceipt/getExcelDownloadList")
    public ResponseObject getExcelDownloadList(@RequestBody PartnerCashReceiptSetDto partnerCashReceiptSetDto) {
        return ResourceConverter.toResponseObject(cashReceiptPartnerService.getExcelDownloadList(partnerCashReceiptSetDto));
    }

    /**
     * 파트너 web - 현금영수증 발급 상세 리스트 엑셀 조회
     */
    @PostMapping("/cashReceipt/getExcelDownloadDetailList")
    public ResponseObject getExcelDownloadDetailList(@RequestBody PartnerCashReceiptDetailSetDto partnerCashReceiptDetailSetDto) {
        return ResourceConverter.toResponseObject(cashReceiptPartnerService.getExcelDownloadDetailList(partnerCashReceiptDetailSetDto));
    }
}