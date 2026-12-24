package com.wemakeprice.escrow.common.dto.toss.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TossResponse<T extends TossResponseData> {

    @Schema(description = "응답코드 (SUCCESS/FAIL)", required = true)
    private String code;

    @Schema(description = "에러일 경우 사유 응답")
    private String message;

    @Schema(description = "응답 데이터", required = true)
    private T data;

    public static TossResponse<TossResponseData> create(String code, String message, TossResponseData data) {
        return new TossResponse<>(code, message, data);
    }
}
