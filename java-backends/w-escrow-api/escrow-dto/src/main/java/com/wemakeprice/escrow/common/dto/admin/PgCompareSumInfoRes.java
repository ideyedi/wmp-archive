package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class PgCompareSumInfoRes {

    private String pgKind;
    private long wmApprovalAmt;
    private long wmClaimAmt;
    private long pgApprovalAmt;
    private long pgClaimAmt;
    private long pointApprovalAmt;
    private long pointClaimAmt;
}
