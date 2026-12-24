package com.wemakeprice.escrow.api.service.point;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Getter
@RequiredArgsConstructor
public enum PointUse {
    CAN_USE_POINT("1", "포인트 사용가능"),
    CANNOT_USE_POINT("0", "포인트 사용불가");

    private final String code;
    private final String description;


    private static final Map<String, PointUse> POINT_USE_MAP = Arrays.stream(PointUse.values())
            .collect(Collectors.toMap(PointUse::getCode, Function.identity()));

    public static PointUse from(String code) {
        try {
            return POINT_USE_MAP.get(code);
        }catch (Exception e){
            log.error("포인트 사용 가능 여부 Enum Code 오류. {}", code);
            return CANNOT_USE_POINT;
        }
    }
}
