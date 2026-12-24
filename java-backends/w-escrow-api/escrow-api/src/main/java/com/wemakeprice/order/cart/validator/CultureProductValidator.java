package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.product.CultureProductFinder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50036;

@Component
@RequiredArgsConstructor
public class CultureProductValidator implements CartValidator {

    private final CultureProductFinder cultureProductFinder;

    @Override
    public boolean canApply(CartAggregate cartAggregate) {
        return cartAggregate.isDirectOrder();
    }

    @Override
    public void validate(CartAggregate aggregate) {
        /* 주문단위 검증 (구매하기) */

        /* 상품별 문화비 공제대상 상품여부 체크 */
        List<Prod> products = aggregate.getProducts();
        if (cultureProductFinder.hasCultureWithNormalProducts(products)) {
            long prodNo = 0;
            String prodNm = "";

            Prod prod = cultureProductFinder.getCultureProduct(products);
            if (prod != null) {
                prodNo = prod.getBasic().getProdNo();
                prodNm = prod.getBasic().getProdNm();
            }
            throw new CartValidationException(PROD_VALIDATION_50036, PROD_VALIDATION_50036.getMessage(), prodNo, new String[]{prodNm});
        }
    }

}
