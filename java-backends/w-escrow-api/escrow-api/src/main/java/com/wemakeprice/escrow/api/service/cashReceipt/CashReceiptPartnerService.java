package com.wemakeprice.escrow.api.service.cashReceipt;

import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptDetailGetDto;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptDetailSetDto;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptGetDto;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptSetDto;

import java.util.List;

public interface CashReceiptPartnerService {
    List<PartnerCashReceiptGetDto> getCashReceiptList(PartnerCashReceiptSetDto partnerCashReceiptSetDto);
    List<PartnerCashReceiptDetailGetDto> getCashReceiptDetailList(PartnerCashReceiptDetailSetDto partnerCashReceiptDetailSetDto);
    List<PartnerCashReceiptGetDto> getExcelDownloadList(PartnerCashReceiptSetDto partnerCashReceiptSetDto);
    List<PartnerCashReceiptDetailGetDto> getExcelDownloadDetailList(PartnerCashReceiptDetailSetDto partnerCashReceiptDetailSetDto);
}