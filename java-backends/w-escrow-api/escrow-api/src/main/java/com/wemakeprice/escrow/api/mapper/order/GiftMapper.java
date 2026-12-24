package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.prod.Gift;

@EscrowMasterConnection
public interface GiftMapper {

    void createGift(Gift gift);
}
