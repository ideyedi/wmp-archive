package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "기본 message 출력할 경우 사용")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResultMessagePo {
    @ApiModelProperty(notes = "성공 여부 문자열", required = true)
    private String result;

    @ApiModelProperty(notes = "출력할 메시지", required = true)
    private String message;
}
