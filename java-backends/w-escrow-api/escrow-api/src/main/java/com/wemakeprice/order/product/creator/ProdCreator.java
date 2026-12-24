package com.wemakeprice.order.product.creator;

import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Ticket;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ProdCreator {

    public static Prod of(Basic basic, Ticket ticket) {
        Prod prod = new Prod();
        prod.setBasic(basic);
        prod.setTicket(ticket);
        return prod;
    }
}
