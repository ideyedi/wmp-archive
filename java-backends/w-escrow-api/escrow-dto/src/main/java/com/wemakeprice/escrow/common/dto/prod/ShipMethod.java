package com.wemakeprice.escrow.common.dto.prod;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum ShipMethod {
    OVERSEA_PARCEL("OP", true),  //배송방법(해외구매대행-택배배송)
    OVERSEA_DIRECT("OD", true),  //배송방법(해외구매대행-직접배송)
    PARCEL("KP"), //배송방법(택배배송)
    DIRECT("KD"),  //배송방법(직접배송)
    E_TICKET("TI"), //e-Ticket발급
    LOCAL_TICKET("LT"), //지역상품 Ticket발급
    NONE("NN"); //배송없음

    private final String code;
    private final boolean oversea;

    ShipMethod(String code, boolean oversea) {
        this.code = code;
        this.oversea = oversea;
    }

    ShipMethod(String code) {
        this(code, false);
    }

    private static final Map<String, ShipMethod> SHIP_METHOD_TYPE_MAP = Arrays.stream(ShipMethod.values())
            .collect(Collectors.toMap(ShipMethod::getCode, Function.identity()));

    public static ShipMethod from(String code) {
        return SHIP_METHOD_TYPE_MAP.get(code);
    }
}
