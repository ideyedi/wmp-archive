package com.wemakeprice.escrow.support.wmember.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InnerGrade {
    VIP("VI"),
    STD("ST")
    ;

    private final String code;
}
