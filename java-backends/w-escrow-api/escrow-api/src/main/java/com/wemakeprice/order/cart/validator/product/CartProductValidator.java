package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.cart.validator.CartAggregate;

public interface CartProductValidator {
    boolean canApply(Prod product, CartAggregate cartAggregate);

    void validate(Prod product, CartAggregate aggregate);
}
