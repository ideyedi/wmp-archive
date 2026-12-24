package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.order.production.OrderTicket;

@EscrowMasterConnection
public interface OrderTicketMapper {

    void createOrderTicket(OrderTicket orderTicket);
}
