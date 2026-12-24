package com.wemakeprice.order.api.v1.create;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResponse {
    private boolean success;
    private Integer errorCode;
    private String errorMessage;

    public static ValidationResponse success() {
        return new ValidationResponse(true, null, "성공");
    }

    public static ValidationResponse fail(int errorCode, String errorMessage) {
        return new ValidationResponse(false, errorCode, errorMessage);
    }

    public static ValidationResponse fail(String errorMessage) {
        return new ValidationResponse(false, 9999, errorMessage);
    }
}
