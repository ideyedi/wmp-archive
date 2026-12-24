package com.wemakeprice.order.cart.creator;

import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import java.util.Collections;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ProdCartSaveCreator {

    public static ProdCartSave of(long prodNo, CartOptionSave cartOptionSave) {
        return ProdCartSave.create(prodNo, Collections.singletonList(cartOptionSave));
    }
}
