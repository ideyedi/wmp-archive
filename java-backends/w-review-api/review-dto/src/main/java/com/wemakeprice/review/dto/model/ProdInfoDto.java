package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 상품 대표 이미지 정보를 가져오기 위한 DTO
 */
@Data
@Api(description = "상품 관련 정보 DTO")
@Alias("prodInfoDto")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ProdInfoDto implements Serializable {
    private static final long serialVersionUID = -4692987820952048043L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 ID", required = true)
    private Long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 리스트 이미지1 경로 (직사각형 이미지 449 x 248)", required = true)
    private String imgProdList1;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 리스트 이미지2 경로 (정사각형 이미지 303 x 303)", required = true)
    private String imgProdList2;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 앱 원컷 이미지 경로 (직사각형 이미지 580 x 320)", required = true)
    private String imgAppOnecut;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "성인 상품 판단할 수 있는 필드 (4일 경우 성인상품)", required = true)
    private Integer eventFlag;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 원컷 이미지 경로 (정사각형 이미지 460 x 460)", required = true)
    private String onecut;

    public ProdInfoDto(Long prodNo) {
        this.prodNo = prodNo;
    }

    public ProdInfoDto() {
    }
}
