package com.wemakeprice.order.toss.creator;

import com.wemakeprice.escrow.common.dto.toss.order.TossOrderDeniedProduct;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TossOrderDeniedProductCreator {

    public static TossOrderDeniedProduct of(String productId, String failReason) {
        return TossOrderDeniedProduct.create(productId, failReason);
    }
}
