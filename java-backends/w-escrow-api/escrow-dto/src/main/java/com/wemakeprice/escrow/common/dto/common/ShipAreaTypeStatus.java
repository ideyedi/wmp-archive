package com.wemakeprice.escrow.common.dto.common;

import io.swagger.annotations.Api;
import lombok.Data;
import lombok.Getter;

/**
 * 배송지역유형 결과코드 정보
 */
@Data
@Api(description = "배송지 조회 DTO")
public class ShipAreaTypeStatus{
    /* 정상: A000, 결과없음: A001 */
    private String code;
    /* 응답결과 메시지 */
    private String message;
}

