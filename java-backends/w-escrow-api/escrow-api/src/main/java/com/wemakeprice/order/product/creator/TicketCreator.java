package com.wemakeprice.order.product.creator;

import com.wemakeprice.escrow.common.dto.prod.Ticket;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TicketCreator {

    public static Ticket from(String linkType) {
        Ticket ticket = new Ticket();
        ticket.setLinkType(linkType);
        return ticket;
    }
}
