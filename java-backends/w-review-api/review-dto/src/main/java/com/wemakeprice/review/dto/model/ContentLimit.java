package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 28..
 */
@Data
@Api(description = "모바일 텍스트 입력 글자수 제한")
public class ContentLimit implements Serializable {
    private static final long serialVersionUID = 797496189557925245L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "최소 입력값", required = true)
    private Integer min;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "최대 입력값", required = true)
    private Integer max;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "경고 문구", required = true)
    private String defaultText;

}
