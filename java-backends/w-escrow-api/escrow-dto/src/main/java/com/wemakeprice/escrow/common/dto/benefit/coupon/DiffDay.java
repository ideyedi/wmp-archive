package com.wemakeprice.escrow.common.dto.benefit.coupon;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public enum DiffDay {

    INSTANCE;

    public static final String VALID_TYPE_TIME = "TIME";

    public String get(String validType, String validDiffDay) {
        // 유형이 TIME일경우 24시간으로 나누어 계산
        if (VALID_TYPE_TIME.equals(validType)) {
            return timeToDay(validDiffDay);
        }
        return validDiffDay;
    }

    private String timeToDay(String time) {
        try {
            return String.valueOf(Long.parseLong(time) / 24); // 시간을 일(24시)로 계산
        } catch (Exception e) {
            log.error("Can't timeToDay ... time={}", time);
            return time;
        }
    }
}
