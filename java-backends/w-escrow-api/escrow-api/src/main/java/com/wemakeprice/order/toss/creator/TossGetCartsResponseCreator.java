package com.wemakeprice.order.toss.creator;

import com.wemakeprice.escrow.common.dto.toss.cart.TossCartProduct;
import com.wemakeprice.escrow.common.dto.toss.price.TossPriceInfo;
import com.wemakeprice.escrow.common.dto.toss.response.TossGetCartsResponse;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TossGetCartsResponseCreator {

    public static TossGetCartsResponse empty() {
        TossPriceInfo priceInfo = TossPriceInfoCreator.from(Collections.emptyList());
        return TossGetCartsResponse.create(Collections.emptyList(), priceInfo, null);
    }

    public static TossGetCartsResponse success(List<TossCartProduct> cartProducts) {
        TossPriceInfo priceInfo = TossPriceInfoCreator.from(cartProducts);
        String lastId = makeLastId(cartProducts);
        return TossGetCartsResponse.create(cartProducts, priceInfo, lastId);
    }

    private static String makeLastId(List<TossCartProduct> cartProducts) {
        if (CollectionUtils.isEmpty(cartProducts)) {
            return null;
        }

        return cartProducts.get(cartProducts.size() - 1).getProductId();
    }
}
