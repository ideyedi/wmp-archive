package com.wemakeprice.escrow.common.dto.common;

import io.swagger.annotations.Api;
import lombok.Data;

/**
 * 배송지역유형 Response
 */
@Data
@Api(description = "배송지역유형 조회 DTO")
public class ShipAreaTypeResponse{
    /* 일반: NORMAL, 제주도: JEJU, 도서산간: REMOTE */
    private String remoteType;
    /* 배송지역유형 결과코드 정보 */
    private ShipAreaTypeStatus responseStatus;
}

