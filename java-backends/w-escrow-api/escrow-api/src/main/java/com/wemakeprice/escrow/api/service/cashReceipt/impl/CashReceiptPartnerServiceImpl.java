package com.wemakeprice.escrow.api.service.cashReceipt.impl;

import com.wemakeprice.escrow.api.mapper.order.CashReceiptMapper;
import com.wemakeprice.escrow.api.service.cashReceipt.CashReceiptPartnerService;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptDetailGetDto;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptDetailSetDto;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptGetDto;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptSetDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class CashReceiptPartnerServiceImpl implements CashReceiptPartnerService {
    @Autowired
    private CashReceiptMapper cashReceiptMapper;

    public List<PartnerCashReceiptGetDto> getCashReceiptList(PartnerCashReceiptSetDto partnerCashReceiptSetDto) {
        return cashReceiptMapper.selectCashReceiptListForPartner(partnerCashReceiptSetDto);
    }

    public List<PartnerCashReceiptDetailGetDto> getCashReceiptDetailList(PartnerCashReceiptDetailSetDto partnerCashReceiptDetailSetDto) {
        return cashReceiptMapper.selectCashReceiptDetailListForPartner(partnerCashReceiptDetailSetDto);
    }

    public List<PartnerCashReceiptGetDto> getExcelDownloadList(PartnerCashReceiptSetDto partnerCashReceiptSetDto) {
        return cashReceiptMapper.selectCashReceiptListForPartner(partnerCashReceiptSetDto);
    }

    public List<PartnerCashReceiptDetailGetDto> getExcelDownloadDetailList(PartnerCashReceiptDetailSetDto partnerCashReceiptDetailSetDto) {
        return cashReceiptMapper.selectCashReceiptDetailListForPartner(partnerCashReceiptDetailSetDto);
    }
}