package com.wemakeprice.escrow.common.model;

public enum UserAgentType {

    PC,
    APP,
    MWEB,
    UNKNOWN
    ;

    public static UserAgentType ofName(String name) {
        try {
            return valueOf(name);
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}
