package com.wemakeprice.escrow.api.service.cart;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CartTypeDecider {

    /**
     * CartType을 결정한다.
     * Wstyle 상품을 Wstyle앱에서 장바구니 담기 했을 경우는 WST
     * 그외에는 null
     */
    public Cart.CartType decideCartType(List<Prod> prodList, boolean isWStyleAppRequest) {
        if (!isWStyleAppRequest) {
            return null;
        }

        return Optional.ofNullable(prodList)
                .map(p -> p.get(0))
                .map(Prod::getBasic)
                .map(Basic::getMallType)
                .map(mallType -> {
                    if (Cart.CartType.WST.name().equals(mallType)) {
                        return Cart.CartType.WST;
                    }
                    return null;
                }).orElse(null);
    }
}
