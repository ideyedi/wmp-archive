package com.wemakeprice.escrow.common.dto.payment;

import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import lombok.Data;

@Data
public class PgApprovalImport {
    String pgMid;
    String pgOid;
    String completedDt;
    String parentMethodCd;
    String pgKind;
    String pgTid;
    String divisionBusiness;
    String paymentAmount;
    String approvalAmount;
    String originCompletedDt;
    String originPgTid;
    String resultCode;
    String regDt;
}