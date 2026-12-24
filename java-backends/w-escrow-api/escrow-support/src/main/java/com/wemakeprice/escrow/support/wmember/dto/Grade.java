package com.wemakeprice.escrow.support.wmember.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Grade {
    FAMILY("FA"),
    VIP("VI")
    ;

    private String code;
}
