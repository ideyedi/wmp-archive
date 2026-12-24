package com.wemakeprice.order.adaptor.v1.ordersheet.user;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ShipDoorAccessDto {
    private String code;
    private String displayText;
    private int displayOrder;
    private boolean enterExtra;
    private boolean needExtra;


    public static ShipDoorAccessDto of(String code, String displayText, boolean enterExtra, boolean needExtra, int displayOrder) {
        ShipDoorAccessDto dto = new ShipDoorAccessDto();
        dto.setCode(code);
        dto.setDisplayText(displayText);
        dto.setEnterExtra(enterExtra);
        dto.setNeedExtra(needExtra);
        dto.setDisplayOrder(displayOrder);
        return dto;
    }
}
