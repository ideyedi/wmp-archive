package com.wemakeprice.review.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "샘플 컨트롤러 예제용도")
public class SampleDto {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "샘플 ID", required = true)
    private String id;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "샘플 PASSWORD", required = true)
    private String password;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @ApiModelProperty(notes = "샘플 NAME")
    private String name;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "샘플 AGE")
    private Integer age;
}
