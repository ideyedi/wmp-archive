package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.EqualsAndHashCode;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "이미지 정보")
@Alias("Image")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class Image extends AttachFileInfo implements Serializable {
    private static final long serialVersionUID = -506892789801812255L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "이미지 url", required = true)
    private String url;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "이미지 가로 사이즈(pixel)", required = true)
    private Integer width;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "이미지 세로 사이즈(pixel)", required = true)
    private Integer height;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    @JsonProperty
    @ApiModelProperty(notes = "정보 저장용")
    private ReviewAttachFile reviewAttachFile;
}
