package com.wemakeprice.order.cart.validator;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import java.util.Collections;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CartValidateAggregator {

    private final CartAggregator cartAggregator;
    private final List<CartValidator> cartValidators;

    public CartValidateAggregator(CartAggregator cartAggregator
            , UserValidator userValidator
            , CultureProductValidator cultureProductValidator
            , OrderRestrictionETicketValidator eTicketValidator
            , OrderRestrictionLocalProductValidator orderRestrictionLocalProductValidator
            , MartRealStockValidator martRealStockValidator
            , CartProductValidateAggregator cartProductValidateAggregator) {

        this.cartAggregator = cartAggregator;
        this.cartValidators = Lists.newArrayList(
            userValidator, cultureProductValidator, eTicketValidator, orderRestrictionLocalProductValidator
            , cartProductValidateAggregator, martRealStockValidator
        );
    }

    public void validate(DealCartSave dealCartSave) throws Exception {
        CartAggregate cartAggregate = cartAggregator.create(dealCartSave);
        this.validate(cartAggregate);
    }

    public void validate(DealCartSave dealCartSave, User user, Prod product) {
        CartAggregate cartAggregate = new CartAggregate(dealCartSave, user, Collections.singletonList(product));
        this.validate(cartAggregate);
    }

    /**
     * 상품 관련 Validation
     */
    private void validate(CartAggregate cartAggregate) {
        cartValidators.stream()
            .filter(v -> v.canApply(cartAggregate))
            .forEach(v -> v.validate(cartAggregate));
    }
}
