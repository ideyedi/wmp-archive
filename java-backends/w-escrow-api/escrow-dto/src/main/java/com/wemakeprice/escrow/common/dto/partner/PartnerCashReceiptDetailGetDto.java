package com.wemakeprice.escrow.common.dto.partner;

import lombok.Data;

@Data
public class PartnerCashReceiptDetailGetDto {
    private String pgMid;
    private String platform;
    private String method;
    private long bundleNo;
    private long purchaseNo;
    private String pgOid;
    private String cashReceiptNum;
    private String partnerId;
    private long amount;
    private String completedDt;
    private String regDt;
    private String shipCompleteDt;      //배송완료일
}