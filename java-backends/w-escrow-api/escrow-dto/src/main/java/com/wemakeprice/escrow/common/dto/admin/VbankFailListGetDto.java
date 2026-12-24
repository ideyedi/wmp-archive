package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class VbankFailListGetDto {
    private long mid;
    private long purchaseNo;
    private long paymentNo;
    private String buyerNm;
    private String buyerPhone;
    private long pgPaymentPrice;
    private String pgKind;
    private String pgOid;
    private String paymentStatus;
    private String paymentStatusNm;
    private String resultCd;
    private String resultMessage;
    private String requestOrderDt;
    private String cancelOrderDt;
    private String vbankNotiDt;
    private String execBatchDt;
}
