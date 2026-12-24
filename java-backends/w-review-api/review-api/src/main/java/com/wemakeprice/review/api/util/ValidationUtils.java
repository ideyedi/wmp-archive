package com.wemakeprice.review.api.util;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

public class ValidationUtils {

    private ValidationUtils() {
        throw new AssertionError("Could not create an instance.");
    }

    /**
     * <p>
     * 인자 값으로 주어진 시작 날짜로 부터, 종료일 까지의 범위가 특정 기간을 초과하는지 확인.
     * </p>
     * @param fromDate
     * @param toDate
     * @param period
     * @return
     */
    public static boolean checkOverPeriodByMonth(String fromDate, String toDate, int period) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        LocalDate toLocalDate = LocalDate.parse(toDate, formatter);
        LocalDate fromLocalDate = LocalDate.parse(fromDate, formatter);

        return toLocalDate.minus(Period.ofMonths(period)).isAfter(fromLocalDate);
    }
}
