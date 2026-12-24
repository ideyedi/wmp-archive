package com.wemakeprice.review.dto.model;

import lombok.Getter;

/**
 * 디바이스(pc, mobile)를 구분하기 위한 enum
 */
public enum DeviceTypeCode {
    PC(1,"PC"),
    MOBILE(2,"MOBILE"),
    MWEB(3,"MOBILE WEB");

    /**
     * 디바이스 코드
     */
    @Getter
    private int code;

    /**
     * 디바이스 명
     */
    @Getter
    private String device;

    DeviceTypeCode(int code, String device) {
        this.code = code;
        this.device = device;
    }
}
