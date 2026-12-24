package com.wemakeprice.order.user;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_PURCHASE_VALIDATION_50213;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserPurchaseRestrictValidator {
    private final BlackUserFilter blackUserFilter;

    public void validate(long mid, List<BlackUserInfo> blackUserList) {
        if (mid > 0 && CollectionUtils.isNotEmpty(blackUserList)) {
            String endDate = Optional.ofNullable(blackUserFilter.filterPurchaseRestrict(blackUserList))
                    .map(BlackUserInfo::getEndDate)
                    .orElse(null);

            if (StringUtils.isNotBlank(endDate)) {
                String dispEndDate = DateTimeUtils.parseDateStrToDateStr(endDate, DateTimeUtils.LONG_DATE_TIME, DateTimeUtils.SHORT_DATE);
                log.info("endDate : {}", dispEndDate);
                throw new CartValidationException(CART_PURCHASE_VALIDATION_50213, CART_PURCHASE_VALIDATION_50213.getMessage(), new String[]{dispEndDate});
            }
        }
    }
}
