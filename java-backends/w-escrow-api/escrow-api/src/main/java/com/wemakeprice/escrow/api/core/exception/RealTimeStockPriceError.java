package com.wemakeprice.escrow.api.core.exception;

import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RealTimeStockPriceError {

    STOCK_SHORT("[판매업체 실시간 재고체크] 재고 부족", EscrowApiResult.ORDER_CREATE_ERROR_5117)
    , STOCK_ERROR_RESPONSE("[판매업체 실시간 재고체크] 정의되지 않은 오류 발생", EscrowApiResult.ORDER_CREATE_ERROR_5118)
    , STOCK_INTERNAL_ERROR("[판매업체 실시간 재고체크] 시스템 연동 중 오류 발생", EscrowApiResult.ORDER_CREATE_ERROR_5118)
    , STOCK_TIMEOUT("[판매업체 실시간 재고체크] 타임아웃 발생", EscrowApiResult.ORDER_CREATE_ERROR_5119)

    , PRICE_DIFFERENCE("[판매업체 실시간 가격체크] 가격 상이", EscrowApiResult.ORDER_CREATE_ERROR_5218)
    , PRICE_ERROR_RESPONSE("[판매업체 실시간 가격체크] 정의되지 않은 오류 발생", EscrowApiResult.ORDER_CREATE_ERROR_5219)
    , PRICE_INTERNAL_ERROR("[판매업체 실시간 가격체크] 시스템 연동 중 오류 발생", EscrowApiResult.ORDER_CREATE_ERROR_5219)
    , PRICE_TIMEOUT("[판매업체 실시간 가격체크] 타임아웃 발생", EscrowApiResult.ORDER_CREATE_ERROR_5220)
    ;

    private final String logMessage;
    private final EscrowApiResult apiResult;
}
