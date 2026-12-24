package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 마이페이지 뷰 모델 - PC")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ProdMainImgDto {
    @JsonProperty
    @ApiModelProperty(notes = "상품 썸네일 정보. (정사각형: 70*70)")
    private ProdImageDto thumb;

    @JsonProperty
    @ApiModelProperty(notes = "상품 이미지 정보. (정사각형: 368*368)")
    private ProdImageDto largeImg;

    @JsonProperty
    @ApiModelProperty(notes = "상품 이미지 정보. (정사각형: 166*266)")
    private ProdImageDto mediumImg;

    @JsonProperty
    @ApiModelProperty(notes = "상품 이미지 정보. (정사각형: 160*160)")
    private ProdImageDto smallImg;
}
