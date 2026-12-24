package com.wemakeprice.order.user;

import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.wemakeprice.escrow.common.Constants.USER_RESTRICT_PURCHASE;

@Slf4j
@Component
public class BlackUserFilter {

    /**
     * 회원 구매제한 체크
     */
    public BlackUserInfo filterPurchaseRestrict(List<BlackUserInfo> blackUserInfos) {
        for (BlackUserInfo blackUser : blackUserInfos) {
            if (blackUser.getBlackUserType() == USER_RESTRICT_PURCHASE) {
                try {
                    DateTime startDate = DateTimeUtils.parseFormatedStrToDate(DateTimeUtils.LONG_DATE_TIME, blackUser.getStartDate());
                    DateTime endDate = DateTimeUtils.parseFormatedStrToDate(DateTimeUtils.LONG_DATE_TIME, blackUser.getEndDate());

                    if (DateTimeUtils.isBetween(startDate, endDate)) {
                        log.info("구매제한체크 - blackUser : {}", blackUser);
                        return blackUser;
                    }

                } catch (Exception e) {
                    log.info("구매제한체크 - 구매제한 만료 시간 이상", e);
                    break;
                }
            }
        }
        return null;
    }
}
