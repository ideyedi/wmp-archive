package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.mapper.order.CartPathSelectMapper;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class OrderSheetCartPathValidator {

    private final CartPathSelectMapper cartPathSelectMapper;

    public void validate(long loginMid, long cartPathNo) throws Exception {
        Long mid = cartPathSelectMapper.selectMidByCartPathNo(cartPathNo);

        if (mid == null || mid != loginMid) {
            throw new CartValidationException(EscrowApiResult.CART_PURCHASE_VALIDATION_50225);
        }
    }
}
