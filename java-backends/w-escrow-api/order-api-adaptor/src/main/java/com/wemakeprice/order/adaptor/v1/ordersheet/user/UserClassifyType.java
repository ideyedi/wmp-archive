package com.wemakeprice.order.adaptor.v1.ordersheet.user;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum UserClassifyType {
    NORMAL(10),
    BUSINESS(15),
    MD(20),
    SELLER(30),
    CS(40);

    private Integer code;

    private static final Map<Integer, UserClassifyType> TYPE_MAP = Arrays.stream(UserClassifyType.values())
            .collect(Collectors.toMap(UserClassifyType::getCode, Function.identity()));

    public static UserClassifyType get(Integer code) {
        return TYPE_MAP.get(code) != null ? TYPE_MAP.get(code) : NORMAL;
    }
}
