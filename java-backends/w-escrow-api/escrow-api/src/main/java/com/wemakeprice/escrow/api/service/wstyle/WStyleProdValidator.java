package com.wemakeprice.escrow.api.service.wstyle;

import com.google.common.base.Joiner;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.util.AppPlatformUtils;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.order.product.Products;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
public class WStyleProdValidator {
    private final String W_STYLE_CART_TYPE = Cart.CartType.WST.name();
    private final Predicate<Basic> IS_W_STYLE_PROD = basic -> W_STYLE_CART_TYPE.equals(basic.getMallType());
    private final Predicate<Basic> IS_NOT_W_STYLE_PROD = IS_W_STYLE_PROD.negate();

    /**
     * W스타일 앱에서는 W스타일 상품만 구매가능.
     *
     * @param request
     */
    public void validateForOrder(OrderRequest request) {
        if (!AppPlatformUtils.isWStyleAppRequest()) {
            return;
        }

        List<Prod> products = Optional.of(request)
                .map(OrderRequest::getProducts)
                .map(Products::getValues)
                .orElse(Collections.emptyList());

        boolean isAllWStyleProds = products.stream()
                .map(Prod::getBasic)
                .allMatch(IS_W_STYLE_PROD);

        if (!isAllWStyleProds) {
            List<String> notWStyleProdNms = products.stream()
                    .map(Prod::getBasic)
                    .filter(IS_NOT_W_STYLE_PROD)
                    .map(Basic::getProdNm)
                    .collect(Collectors.toList());
            throw new InvalidRequestParameterException(
                    EscrowApiResult.ORDER_CREATE_ERROR_5255,
                    String.format(EscrowApiResult.ORDER_CREATE_ERROR_5255.getMessage(), Joiner.on("\n").join(notWStyleProdNms)));
        }
    }
}
