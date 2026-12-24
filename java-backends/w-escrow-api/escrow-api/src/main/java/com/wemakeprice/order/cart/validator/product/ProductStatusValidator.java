package com.wemakeprice.order.cart.validator.product;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.product.SaleStatus;
import org.springframework.stereotype.Component;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50000;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50003;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50004;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50008;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50020;

@Component
public class ProductStatusValidator implements CartProductValidator {
    @Override
    public boolean canApply(Prod product, CartAggregate cartAggregate) {
        return true;
    }

    @Override
    public void validate(Prod product, CartAggregate aggregate) {
        checkDisplay(product, aggregate);
        checkSaleStatus(product, aggregate);
        checkBasketLimit(product, aggregate);
    }


    private void checkSaleStatus(Prod product, CartAggregate aggregate) {
        //3.상품상태='판매종료'
        if (product.getSaleStatus() == SaleStatus.CLOSE) {
            throw new CartValidationException(PROD_VALIDATION_50003, PROD_VALIDATION_50003.getMessage(), product.getProdNo(), aggregate.getCartOrPurchaseMsg());
        }
        //4.상품상태='판매중지', 5.상품의 판매상태='품절'
        if (product.getSaleStatus() == SaleStatus.STOP) {
            throw new CartValidationException(PROD_VALIDATION_50004, PROD_VALIDATION_50004.getMessage(), product.getProdNo(), aggregate.getCartOrPurchaseMsg());
        }
    }

    private void checkDisplay(Prod product, CartAggregate aggregate) {
        if (product.isDisplay()
        ||  (AppPlatformUtils.isWStyleAppRequest() && product.isWStyleDisplay())) {
            return;
        }

        if (aggregate.isDeal()) {
            throw new CartValidationException(PROD_VALIDATION_50020, PROD_VALIDATION_50020.getMessage(), product.getProdNo(), aggregate.getCartOrPurchaseMsg());
        }
        throw new CartValidationException(PROD_VALIDATION_50000, PROD_VALIDATION_50000.getMessage(), product.getProdNo());
    }

    private void checkBasketLimit(Prod product, CartAggregate aggregate) {
        if (!product.isBasketLimit()) {
            return;
        }
        // 장바구니 제한 체크
        // 딜에서 구매하거나 장바구니 담을경우,
        if (!aggregate.isDirectOrder()) {
            throw new CartValidationException(PROD_VALIDATION_50008, PROD_VALIDATION_50008.getMessage(), product.getProdNo());
        }
    }
}
