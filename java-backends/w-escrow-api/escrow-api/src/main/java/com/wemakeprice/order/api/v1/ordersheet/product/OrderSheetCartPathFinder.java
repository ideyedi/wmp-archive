package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.mapper.order.CartPathSelectMapper;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50302;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_COMMON_VALIDATION_50308;

@Component
@RequiredArgsConstructor
public class OrderSheetCartPathFinder {
    private final CartPathSelectMapper cartPathSelectMapper;
    /**
     * 고객의 주문상품을 조회
     *
     * @return
     */
    public List<Cart> getCartPathList(long mid, String sessionId, long cartPathNo, long cartNo) {
        List<Cart> cartList = cartPathSelectMapper.selectCartPathList(mid, sessionId, cartPathNo, cartNo);
        if (EscrowStringUtils.isNotEmpty(cartList)) {
            Date compareDate = DateTimeUtils.addMinutes(DateTimeUtils.getCurrentDate(), Constants.CART_PATH_SEED_INTERVAL_MINUTE);
            boolean isOrderLimit = cartList.stream().filter(p -> p.getCreateDt().getTime() < compareDate.getTime()).findFirst().isPresent();

            if (isOrderLimit) {
                throw new CartValidationException(CART_COMMON_VALIDATION_50308, CART_COMMON_VALIDATION_50308.getMessage());
            }
        } else {
            //주문가능한 상품이 없습니다 Exception발생
            throw new CartValidationException(CART_COMMON_VALIDATION_50302, CART_COMMON_VALIDATION_50302.getMessage());
        }

        return cartList;
    }

}
