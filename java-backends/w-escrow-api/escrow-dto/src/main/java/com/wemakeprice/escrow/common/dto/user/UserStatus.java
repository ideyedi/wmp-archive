package com.wemakeprice.escrow.common.dto.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserStatus {

    NON_USER("Y", "비회원"),
    USER("N", "회원"),
    NORMAL("1", "정상"),
    PASSWORD_CHANGE_WAITING("2", "비번수정대기"),
    DELETING("3", "탈퇴"),
    DELETED("4", "탈퇴완료"),
    DORMANT("6", "휴면");

    private final String code;
    private final String description;

    public static boolean isNonUser(String code) {
        return NON_USER.code.equals(code);
    }
}
