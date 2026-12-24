package com.wemakeprice.escrow.api.core.exception;

import com.wemakeprice.escrow.common.dto.toss.response.TossOrderResponse;
import lombok.Getter;

public class TossOrderRequestRuntimeException extends RuntimeException {

    @Getter
    private final TossOrderResponse data;

    public TossOrderRequestRuntimeException(TossOrderResponse data) {
        super(data.getFailReason());
        this.data = data;
    }
}