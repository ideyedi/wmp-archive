package com.wemakeprice.escrow.common.dto.admin;

import lombok.Data;

@Data
public class WmpPointCompareSumInfoRes {

    private long wmpApprovalCashPoint;
    private long wmpApprovalFreePoint;
    private long wmpCancelCashPoint;
    private long wmpCancelFreePoint;

    private long pointApprovalCashPoint;
    private long pointApprovalFreePoint;
    private long pointCancelCashPoint;
    private long pointCancelFreePoint;

}
