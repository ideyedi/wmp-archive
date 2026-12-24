package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "json 기본 뷰")
public class DefaultJsonView implements Serializable {
    private static final long serialVersionUID = -2285003443373639038L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "데이터", required = true)
    private Object data;

}
