package com.wemakeprice.escrow.common.dto.ship;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ShipMng {
    PARTNER("S", "파트너"),
    LOGISTICS_CENTER("W", "물류센터"),
    WARE_HOUSE("O", "사외창고");

    private final String code;
    private final String description;
}
