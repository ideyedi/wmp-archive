package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.product.ProductType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.ProdConstants.E_TICKET_PROD_PURCHASE_LIMIT_COUNT;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50046;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50048;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50049;

@Component
public class OrderRestrictionETicketValidator implements CartValidator {

    @Override
    public boolean canApply(CartAggregate cartAggregate) {
        return cartAggregate.hasProduct(ProductType.E_TICKET);
    }

    @Override
    public void validate(CartAggregate aggregate) {

        /* 비배송상품 (E티켓,지역상품) */

        // 1. 비회원 제한
        if (!aggregate.isMember()) {
            throw new CartValidationException(PROD_VALIDATION_50046, PROD_VALIDATION_50046.getMessage());
        }
        // 2-1. E티켓 장바구니 담기 제한
        if (!aggregate.isDirectOrder()) {
            throw new CartValidationException(PROD_VALIDATION_50049, PROD_VALIDATION_50049.getMessage());
        }

        // 2-2. E티켓 최대구매수량(30개) 제한
        List<Prod> eTicketProducts = aggregate.getProducts(ProductType.E_TICKET);
        List<Long> productNos = eTicketProducts.stream()
                .map(Prod::getProdNo)
                .collect(Collectors.toList());

        DealCartSave request = aggregate.getRequest();
        int totalQuantity = request.getProdCartSave().stream()
                .filter(p -> productNos.contains(p.getProdNo()))
                .flatMap(p -> p.getCartOptionSave().stream())
                .mapToInt(CartOptionSave::getQty)
                .sum();

        if (totalQuantity > E_TICKET_PROD_PURCHASE_LIMIT_COUNT) {
            throw new CartValidationException(PROD_VALIDATION_50048, PROD_VALIDATION_50048.getMessage(), new String[]{"30"});
        }
    }
}
