package com.wemakeprice.escrow.api.service.stock.item;

import com.wemakeprice.escrow.support.dto.CodeEnum;

public enum StockStatus implements CodeEnum {

    INIT("S0"), //재고 가차감
    COMPLETE("S3"), //재고 구매완료
    CANCEL("S7"), //무통장입금취소(고객,어드민)
    FAIL_ORDER("S8"), //재고 구매실패(무통장입금만료)
    FAIL_VALID("S9"); //재고 구매실패(PG/정합성 등)

    private final String code;

    StockStatus(String code ) {
        this.code = code;
    }

    @Override
    public String getCode() {
        return code;
    }
}
