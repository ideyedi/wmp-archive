package com.wemakeprice.review.dto.model.front;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import org.apache.ibatis.type.Alias;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "프론트 API 에서 받아오는 상품 정보")
@Alias("prodInfoData")
public class ProdInfoData {
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 Id", required = true)
    private Long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "이미지 정보", required = true)
    private String imgLogo;

    @JsonProperty
    @ApiModelProperty(notes = "이미지의 가로 크기")
    private int imgWidth;

    @JsonProperty
    @ApiModelProperty(notes = "이미지의 세로 크기")
    private int imgHeight;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "성인 상품 여부(true = 성인상품)", required = true)
    private boolean isAdult;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 노출여부(P:평점만 노출, N:제한없음)")
    private String reviewDispYn;

}
