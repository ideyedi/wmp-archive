package com.wemakeprice.order.cart.validator;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50035;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.order.user.BlackUserFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class UserValidator implements CartValidator {

    private final BlackUserFilter blackUserFilter;

    /**
     * 구매제한 체크(cartProdValidation, cartValidation에 동일 메소드 존재)
     */
    @Override
    public void validate(CartAggregate aggregate) {
        User user = aggregate.getUser();
        if (CollectionUtils.isEmpty(user.getBlackUserInfo())) {
            return;
        }

        BlackUserInfo blackUserInfo = blackUserFilter.filterPurchaseRestrict(user.getBlackUserInfo());
        if (blackUserInfo != null && StringUtils.hasText(blackUserInfo.getEndDate())) {
            String dispEndDate = DateTimeUtils.parseDateStrToDateStr(blackUserInfo.getEndDate(), DateTimeUtils.LONG_DATE_TIME, DateTimeUtils.SHORT_DATE);
            throw new CartValidationException(PROD_VALIDATION_50035, PROD_VALIDATION_50035.getMessage(), new String[]{dispEndDate});
        }
    }

    @Override
    public boolean canApply(CartAggregate cartAggregate) {
        // 블랙컨슈머 구매제한 체크(회원 & 구매하기)
        return cartAggregate.isMember()
                && cartAggregate.isDirectOrder();
    }
}
