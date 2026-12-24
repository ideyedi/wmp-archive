package com.wemakeprice.order.toss.creator;

import com.wemakeprice.escrow.common.dto.toss.order.TossOrderDeniedProduct;
import com.wemakeprice.escrow.common.dto.toss.price.TossPriceInfo;
import com.wemakeprice.escrow.common.dto.toss.response.TossOrderResponse;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TossOrderResponseCreator {

    public static TossOrderResponse success(long orderId) {
        TossPriceInfo priceInfo = TossPriceInfoCreator.empty();

        return TossOrderResponse.builder()
            .orderResultType("SUCCESS")
            .orderId(String.valueOf(orderId))
            .priceInfo(priceInfo)
            .build();
    }

    public static TossOrderResponse fail(String failReason) {
        return TossOrderResponseCreator.fail(failReason, Collections.emptyList());
    }

    public static TossOrderResponse fail(String failReason, String productId) {
        TossOrderDeniedProduct orderDeniedProduct = TossOrderDeniedProductCreator.of(productId, failReason);
        return TossOrderResponseCreator.fail(failReason, Collections.singletonList(orderDeniedProduct));
    }

    private static TossOrderResponse fail(String failReason, List<TossOrderDeniedProduct> deniedProducts) {
        return TossOrderResponse.builder()
            .orderResultType("FAIL")
            .failReason(failReason)
            .deniedProducts(deniedProducts)
            .build();
    }
}
