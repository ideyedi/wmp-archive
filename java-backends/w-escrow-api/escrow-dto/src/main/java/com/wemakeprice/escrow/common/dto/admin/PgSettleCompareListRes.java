package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class PgSettleCompareListRes {
    private String pgKind;
    private String mcNm;
    private String mcCd;
    private String pgMid;
    private String completedDt;
    private String basicDt;
    private long purchaseNo;
    private long paymentNo;
    private String pgOid;
    private String pgTid;
    private String parentMethodCd;
    private String paymentAmount;
    private String feeAmount;
    private String vatAmount;
    private String settleAmount;
    private String divisionBusiness;
}
