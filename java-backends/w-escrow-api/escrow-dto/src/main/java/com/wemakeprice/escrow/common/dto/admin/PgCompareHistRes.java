package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class PgCompareHistRes {

    private String pgKind;
    private String mid;
    private String purchaseNo;
    private String claimNo;
    private String wmPgOid;
    private String completedDt;
    private String pgTid;
    private String divisionBusiness;
    private String wmPaymentMethod;
    private String wmPaymentMethodName;
    private String pgPaymentMethod;
    private String pgPaymentMethodName;
    private long wmPaymentAmt;
    private long pgPaymentAmt;
    private long pgDiscountAmt;
    private String pgResultCode;
    private String diffType;
    private String diffTypeName;

    private String paymentStatus;
    private String resultStatus;
    private String failReason;
    private String regId;
    private String processingDate;

}
