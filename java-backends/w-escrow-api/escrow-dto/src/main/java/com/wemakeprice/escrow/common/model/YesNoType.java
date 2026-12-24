package com.wemakeprice.escrow.common.model;

import org.springframework.util.StringUtils;

public enum YesNoType {

    YES("Y", true, 1)
    , NO("N", false, 0)
    ;

    private final String stringValue;
    private final boolean booleanValue;
    private final int integerValue;

    YesNoType(String stringValue, boolean booleanValue, int integerValue) {
        this.stringValue = stringValue;
        this.booleanValue = booleanValue;
        this.integerValue = integerValue;
    }

    public static boolean isYes(String value) {
        return YES.stringValue.equals(value);
    }

    public static boolean isNotYes(String value) {
        return !YES.stringValue.equals(value);
    }

    public static boolean isNo(String value) {
        return NO.stringValue.equals(value);
    }

    public static boolean isNotNo(String value) {
        return !NO.stringValue.equals(value);
    }

    public static boolean isNoOrNone(String value) {
        return StringUtils.isEmpty(value) || NO.stringValue.equals(value);
    }

    public String stringValue() {
        return this.stringValue;
    }

    public boolean booleanValue() {
        return this.booleanValue;
    }

    public int integerValue() {
        return this.integerValue;
    }

    public boolean isYes() {
        return this.equals(YES);
    }

    public boolean isNo() {
        return this.equals(NO);
    }
}
