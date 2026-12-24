package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.order.SafetyIssue;

@EscrowMasterConnection
public interface SafetyIssueMapper {

    void createSafetyIssue (SafetyIssue safetyIssue);
}
