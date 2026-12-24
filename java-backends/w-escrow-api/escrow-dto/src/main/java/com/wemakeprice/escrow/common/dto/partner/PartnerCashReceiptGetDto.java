package com.wemakeprice.escrow.common.dto.partner;

import lombok.Data;

@Data
public class PartnerCashReceiptGetDto {
    private String month;
    private long totalAmount;
    private int cnt;
    private String dateType;
}