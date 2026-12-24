package com.wemakeprice.order.cart.validator;

public interface CartValidator {
    boolean canApply(CartAggregate cartAggregate);

    void validate(CartAggregate aggregate);
}
