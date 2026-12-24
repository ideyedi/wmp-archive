package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import org.apache.ibatis.type.Alias;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * wmp_public.deal_prod dto
 */
@Data
@Alias("dealProdMapDto")
public class DealProdMapDto {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "딜 번호.")
    private Long dealNo;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "상품 번호.")
    private Long prodNo;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "우선 순위.")
    private Integer priority;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "메인 여부")
    private String mainYn;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "사용 여부")
    private String useYn;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "수정 일시.")
    private String chgDt;
}
