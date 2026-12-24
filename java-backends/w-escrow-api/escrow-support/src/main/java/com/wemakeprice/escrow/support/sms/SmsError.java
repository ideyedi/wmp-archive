package com.wemakeprice.escrow.support.sms;

import com.wemakeprice.escrow.support.exception.SupportError;
import lombok.Getter;

@Getter
public enum SmsError implements SupportError {
    INVALID_REQUEST("2701", "잘못된 요청입니다."),
    MANY_REQUEST("2702", "휴대폰 인증번호 요청은 1분 내 최대 3회까지만 가능합니다. 1분 후 다시 시도해 주시기 바랍니다."),
    SERVER_ERROR("9000", "일시적으로 서비스를 이용하실 수 없습니다. 잠시 후 다시 요청하세요.");

    private final String code;
    private final String message;

    SmsError(String code, String message) {
        this.code = code;
        this.message = message;
    }

}
