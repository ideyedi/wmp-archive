package com.wemakeprice.order.review;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ReviewResponseCode {

    CODE_6116(6116, "체험단이 아닙니다."),
    CODE_6117(6117, "이미 체험중인 상품이 있습니다."),
    CODE_99999(99999, "시스템 오류");

    private int code;
    private String description;

    public boolean isEquals(int code) {
        return this.code == code;
    }
}
