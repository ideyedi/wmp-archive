package com.wemakeprice.escrow.common.dto.ship;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum ShipDoorAccess {
    PW("PW","공동현관 비밀번호",  true,true,1),
    SO("SO", "경비실 호출", true,false,2),
    FREE("FREE", "자유출입가능", false,false,3);

    private String code;
    private String displayText; //프론트에 노출할 문자
    private boolean enterExtra; //추가정보를 입력받아야 하는지 여부
    private boolean needExtra; //추가정보가 필수인지 여부
    private int displayOrder;  //노출 순서


    ShipDoorAccess(String code, String displayText, boolean enterExtra, boolean needExtra, int displayOrder) {
        this.code = code;
        this.displayText = displayText;
        this.enterExtra = enterExtra;
        this.needExtra = needExtra;
        this.displayOrder = displayOrder;
    }


    private static final Map<String, ShipDoorAccess> TYPE_MAP = Arrays.stream(ShipDoorAccess.values())
            .collect(Collectors.toMap(ShipDoorAccess::getCode, Function.identity()));

    public static ShipDoorAccess find(String code){
        if(StringUtils.isBlank(code)){
            return null;
        }
        return TYPE_MAP.get(code);
    }
}
