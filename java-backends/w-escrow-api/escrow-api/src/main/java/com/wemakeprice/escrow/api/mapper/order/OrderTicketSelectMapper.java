package com.wemakeprice.escrow.api.mapper.order;


import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.order.TicketIssue;

/**
 * Ticket Mapper
 */
@EscrowSlaveConnection
public interface OrderTicketSelectMapper {

    // 티켓 발급업체 정보 조회
    TicketIssue selectTicketPartnerInfo(String partnerId);
}
