package com.wemakeprice.escrow.support.address;

import com.wemakeprice.escrow.support.exception.SupportError;
import lombok.Getter;

@Getter
public enum AddressError implements SupportError {
    INVALID_REQUEST("2701", "잘못된 요청입니다."),
    SERVER_ERROR("9000", "일시적으로 서비스를 이용하실 수 없습니다. 잠시 후 다시 요청하세요.");

    private final String code;
    private final String message;

    AddressError(String code, String message) {
        this.code = code;
        this.message = message;
    }

}
