package com.wemakeprice.escrow.common.dto.order.production;

import lombok.Builder;
import lombok.Setter;

@Builder
@Setter
public class OrderProdExt {
    private long orderNo;
    private String pcstamp;
}
