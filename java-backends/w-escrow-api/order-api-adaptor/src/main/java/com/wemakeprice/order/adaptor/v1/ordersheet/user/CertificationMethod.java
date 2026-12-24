package com.wemakeprice.order.adaptor.v1.ordersheet.user;

public enum CertificationMethod {
    NONE(0,"NONE"),
    SMS_CERT(1,"SMS_CERT"),
    IDENTITY_CERT(2, "IDENTITY_CERT"),
    CAPTCHA_CERT(3, "CAPTCHA_CERT"),
    ;

    private int code;
    private String name;

    CertificationMethod(int code, String name) {
        this.code = code;
        this.name = name;
    }

}
