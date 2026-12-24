package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 24..
 */
@Data
@Api(description = "신고하기 개별 유형 정보")
public class ReportType implements Serializable {
    private static final long serialVersionUID = -6900987017873144974L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "타입 코드(공통 코드 테이블 code)", required = true)
    private Integer reportTypeCd;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "화면 표시 문구", required = true)
    private String content;
}
