package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class PaymentCompareRes {

    private String pgKind;
    private String completedDt;
    private long purchaseNo;
    private String claimNo;
    private String pgOid;
    private String pgTid;
    private String paymentMethod;
    private String paymentMethodName;
    private String paymentAmount;
    private String divisionBusiness;
}
