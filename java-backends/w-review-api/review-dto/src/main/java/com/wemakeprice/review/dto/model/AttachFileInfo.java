package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "첨부 파일 기본 정보")
public class AttachFileInfo implements Serializable {
    private static final long serialVersionUID = -492168018383265264L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "첨부 파일 SEQ (DataType Long)", required = true)
    private Long attachSeq;
}
