package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class WmpPointCompareListRes {
    private String purchaseNo;
    private String paymentNo;
    private String divisionBusiness;
    private String divisionBusinessName;
    private String completedDt;
    private long pointAmount;
    private long wmpAmount;
    private String isCash;
    private String isCashName;
    private String regDt;
    private String parentMethodCd;
    private String parentMethodName;
    private String paymentStatus;
    private String paymentStatusName;

    private String diffTypeName;
}
