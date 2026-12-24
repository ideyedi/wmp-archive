package com.wemakeprice.order.cart.creator;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import java.util.Collections;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DealCartSaveCreator {

    public static DealCartSave of(Cart cart, String selectionYn, ProdCartSave prodCartSave) {
        return DealCartSave.builder()
            .cartNo(cart.getCartNo())
            .mid(cart.getMid())
            .sessionId(cart.getSessionId())
            .selectionYn(selectionYn)
            .prodCartSave(Collections.singletonList(prodCartSave))
            .build();
    }
}
