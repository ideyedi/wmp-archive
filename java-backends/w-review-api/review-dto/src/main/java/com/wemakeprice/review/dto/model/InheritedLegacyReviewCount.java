package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 승계 상품의 레거시 구매후기 건수 정보
 */
@Data
@ToString
public class InheritedLegacyReviewCount implements Serializable {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "승계 상품 번호", required = true)
    private Long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "승계 상품에 해당하는 레거시 구매후기 작성 건수", required = true)
    private Integer totalReviewCount = 0;

}
