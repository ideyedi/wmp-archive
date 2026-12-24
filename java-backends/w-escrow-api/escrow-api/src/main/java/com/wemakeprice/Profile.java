package com.wemakeprice;

import lombok.Getter;

public enum Profile {
    // profiles
    LOCAL("local"),
    DEV("dev"),
    QA("qa"),
    STG("stg"),
    PROD("prod");

    @Getter
    private String code;

    Profile(String code) {
        this.code = code;
    }

}
