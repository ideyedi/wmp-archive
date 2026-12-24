package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.mart.MartProdValidationService;
import com.wemakeprice.order.product.Products;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50057;

@Slf4j
@RequiredArgsConstructor
@Component
public class MartRealStockValidator implements CartValidator {

    private final MartProdValidationService martProdValidationService;

    @Override
    public boolean canApply(CartAggregate cartAggregate) {
        // 마트 상품 실시간 재고 체크
        return cartAggregate.isMartOrder();
    }

    @Override
    public void validate(CartAggregate aggregate) {
        Products products = Products.create(aggregate.getProducts());
        try {
            martProdValidationService.invalidStock(products, aggregate.getRequest().getProdCartSave(), aggregate.getRequest().getBranchId());
        } catch (CartValidationException e) {
            throw new CartValidationException(PROD_VALIDATION_50057, PROD_VALIDATION_50057.getMessage());
        }
    }
}
