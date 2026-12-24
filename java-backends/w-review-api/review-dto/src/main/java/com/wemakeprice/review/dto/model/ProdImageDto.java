package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "상품 API 호출 결과의 이미지 정보 DTO")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ProdImageDto {
    @JsonProperty
    @ApiModelProperty(notes = "이미지 URL 정보")
    private String imgUrl;

    @JsonProperty
    @ApiModelProperty(notes = "이미지의 width")
    private Integer imgWidth;

    @JsonProperty
    @ApiModelProperty(notes = "이미지의 height")
    private Integer imgHeight;

}
