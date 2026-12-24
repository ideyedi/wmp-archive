package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 마이페이지 뷰 모델 - PC")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ProdSaleDto {
    @JsonProperty
    @ApiModelProperty(notes = "상품 대표 가격")
    private Integer salePrice;

    @JsonProperty
    @ApiModelProperty(notes = "상품 판매 기한")
    private String saleEndDt;
}


