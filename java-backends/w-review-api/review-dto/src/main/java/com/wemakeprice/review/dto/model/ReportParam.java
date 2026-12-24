package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "신고하기 파라미터 용")
public class ReportParam implements Serializable {
    private static final long serialVersionUID = 667745566179054299L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "신고유형 코드", required = true)
    @NotNull(message = "옵션 정보는 선택해 주셔야 합니다.")
    private int reportTypeCd;

    @JsonProperty
    @ApiModelProperty(notes = "신고 내용")
    @Size(min = 0, max = 200, message = "200자까지 입력 가능합니다.")
    private String content;

    @JsonProperty
    @ApiModelProperty(notes = "신고자 ID(마스킹 된 상태 - bypass에서 추가)")
    private String userId;

    @JsonProperty
    @ApiModelProperty(notes = "신고자 명(마스킹 된 상태 - bypass에서 추가)")
    private String userName;
}
