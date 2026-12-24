package com.wemakeprice.escrow.api.mapper.admin;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.admin.CommonAdminTarget;

@EscrowSlaveConnection
public interface CommonAdminTargetMapper {
    int targetMatchCount(CommonAdminTarget commonAdminTarget);
}
