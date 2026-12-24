package com.wemakeprice.escrow.common.dto.order.production;

import lombok.Data;

@Data
public class PurchaseUserSnapshot {
    private long userSnapshotNo;
    private long purchaseNo;
    private long mid;
    private String grade;
    private String innerGrade;
    private String regDt;
}
