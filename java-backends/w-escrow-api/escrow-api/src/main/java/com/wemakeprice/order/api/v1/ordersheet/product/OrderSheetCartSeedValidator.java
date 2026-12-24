package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.slave.cart.CartSlaveService;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50221;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSheetCartSeedValidator {
    private final CartSlaveService cartSlaveService;

    public void validate(long mid, String sessionId, long cartNo) throws Exception {
        Cart cartSeedInfo = cartSlaveService.getCartSeedInfo(mid, sessionId, cartNo);
        if (ObjectUtils.isEmpty(cartSeedInfo)) {
            log.warn("cartSeedInfo is empty! mid : {}, sessionId : {}, cartNo : {}", mid, sessionId, cartNo);
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50221, CART_PURCHASE_VALIDATION_50221.getMessage());
        }
        if (cartSeedInfo.getCartNo() != cartNo) {
            throw new CartValidationException(CART_PURCHASE_VALIDATION_50221, CART_PURCHASE_VALIDATION_50221.getMessage());
        }
    }
}
