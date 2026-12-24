package com.wemakeprice.order.product.creator;

import com.wemakeprice.escrow.common.dto.prod.Basic;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BasicCreator {

    public static Basic from(long prodNo) {
        Basic basic = new Basic();
        basic.setProdNo(prodNo);
        return basic;
    }
}
