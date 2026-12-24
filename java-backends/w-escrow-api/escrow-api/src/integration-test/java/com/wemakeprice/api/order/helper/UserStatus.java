package com.wemakeprice.api.order.helper;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserStatus {
    NON_USER("Y", "비회원"),
    USER("N", "회원"),
    NORMAL("1", "정상"),
    PASSWORD_CHANGE_WAITING("2", ""),
    DELETING("3", "탈퇴"),
    DELETED("4", "탈퇴완료"),
    DORMANT("6", "탈퇴완료");

    private final String code;
    private final String description;
}
