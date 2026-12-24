package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.admin.CashReceiptGetDto;
import com.wemakeprice.escrow.common.dto.admin.CashReceiptSetDto;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptDetailGetDto;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptDetailSetDto;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptGetDto;
import com.wemakeprice.escrow.common.dto.partner.PartnerCashReceiptSetDto;

import java.util.List;

@EscrowSlaveConnection
public interface CashReceiptMapper {
    List<CashReceiptGetDto> selectCashReceiptList(CashReceiptSetDto cashReceiptSetDto);

    List<PartnerCashReceiptGetDto> selectCashReceiptListForPartner(PartnerCashReceiptSetDto partnerCashReceiptSetDto);

    List<PartnerCashReceiptDetailGetDto> selectCashReceiptDetailListForPartner(PartnerCashReceiptDetailSetDto partnerCashReceiptDetailSetDto);

    List<CashReceiptGetDto> selectCashReceiptInfo(long paymentNo);

    List<CashReceiptGetDto> selectCashReceiptInfoBySettleBank(long paymentNo);
}