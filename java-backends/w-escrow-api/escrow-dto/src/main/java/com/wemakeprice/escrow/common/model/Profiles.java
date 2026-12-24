package com.wemakeprice.escrow.common.model;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum Profiles {

    LOCAL("local"),
    DEV("dev"),
    QA("qa"),
    STG("stg"),
    PROD("prod");

    private final String code;

    Profiles(String code) {
        this.code = code;
    }

    private static final Map<String, Profiles> PROFILES_MAP = Arrays.stream(Profiles.values()).collect(Collectors.toMap(Profiles::getCode, Function.identity()));

    public static Profiles findByCode(String profile) {
        return PROFILES_MAP.get(profile);
    }

    public boolean isTest() {
        return this == LOCAL || this == DEV || this == QA || this == STG;
    }
}
