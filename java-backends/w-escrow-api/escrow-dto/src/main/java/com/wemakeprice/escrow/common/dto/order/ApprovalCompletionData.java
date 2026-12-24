package com.wemakeprice.escrow.common.dto.order;

import lombok.Data;

@Data
public class ApprovalCompletionData {

    String pgOid;
    String pgTid;
    String pgOrgTid; // inicis 전용 채번 TID
    String reqType; // 입금완료, 취소
    String resultCode; // 결과코드, 성공 : OK, 실패 : fail
    ApprovalCompletionType approvalCompletionType;
}
