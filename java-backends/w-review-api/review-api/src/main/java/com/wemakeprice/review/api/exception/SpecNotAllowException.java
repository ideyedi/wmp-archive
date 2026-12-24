package com.wemakeprice.review.api.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 정해진 규칙에 맞지 않는 입력 값이나 데이터가 있을 경우 발생하는 예외.
 * message 는 모바일이나 PC 웹에서 화면에 출력하는 메시지이기 때문에 수정할 경우 유의해야 함.
 * errorMessage 는 로그에 남는 메시지.
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SpecNotAllowException extends RuntimeException {
    private String errorMessage;

    public SpecNotAllowException() {
    }

    public SpecNotAllowException(String message) {
        super(message);
    }

    public SpecNotAllowException(String message, String errorMessage) {
        super(message);
        this.errorMessage = errorMessage;
    }

}
