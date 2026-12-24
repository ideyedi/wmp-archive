package com.wemakeprice.order.cart.validator;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.cart.validator.product.CartProductValidator;
import com.wemakeprice.order.cart.validator.product.ProductCartDirectBuyValidator;
import com.wemakeprice.order.cart.validator.product.ProductCartSaveRestrictionValidator;
import com.wemakeprice.order.cart.validator.product.ProductLocalLiquorRestrictionValidator;
import com.wemakeprice.order.cart.validator.product.ProductOptionStockChecker;
import com.wemakeprice.order.cart.validator.product.ProductOptionValidator;
import com.wemakeprice.order.cart.validator.product.ProductStatusValidator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CartProductValidateAggregator implements CartValidator {

    private final List<CartProductValidator> cartProdValidators;

    public CartProductValidateAggregator(
            ProductStatusValidator productStatusValidator
          , ProductLocalLiquorRestrictionValidator productLocalLiquorRestrictionValidator
          , ProductOptionValidator productOptionValidator
          , ProductOptionStockChecker productOptionStockChecker
          , ProductCartDirectBuyValidator productCartDirectBuyValidator
          , ProductCartSaveRestrictionValidator productCartSaveRestrictionValidator) {

        this.cartProdValidators = Lists.newArrayList(
            productStatusValidator, productLocalLiquorRestrictionValidator, productOptionValidator
            , productCartDirectBuyValidator, productOptionStockChecker, productCartSaveRestrictionValidator
        );
    }

    @Override
    public boolean canApply(CartAggregate cartAggregate) {
        return true;
    }

    @Override
    public void validate(CartAggregate aggregate) {
        for (Prod product : aggregate.getProducts()) {
            validate(product, aggregate);
        }
    }

    private void validate(Prod product, CartAggregate cartAggregate) {
        cartProdValidators.stream()
            .filter(v -> v.canApply(product, cartAggregate))
            .forEach(v -> v.validate(product, cartAggregate));
    }
}
