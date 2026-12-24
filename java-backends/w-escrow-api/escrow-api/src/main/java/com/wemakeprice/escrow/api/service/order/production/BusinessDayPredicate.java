package com.wemakeprice.escrow.api.service.order.production;

@FunctionalInterface
public interface BusinessDayPredicate {
    boolean isNonBusinessDay(String holidayYn, String nonDeliveryYn, String nonSettleYn);
}