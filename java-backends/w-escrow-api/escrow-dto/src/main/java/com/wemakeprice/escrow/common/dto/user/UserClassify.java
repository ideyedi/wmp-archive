package com.wemakeprice.escrow.common.dto.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserClassify {
    NORMAL(10, "개인회원"),
    BUSINESS(15, "사업자구매회원"),
    MD(20, "MD"),
    SELLER(30, "판매자"),
    CS(40, "CS");

    private final int code;
    private final String description;
}
