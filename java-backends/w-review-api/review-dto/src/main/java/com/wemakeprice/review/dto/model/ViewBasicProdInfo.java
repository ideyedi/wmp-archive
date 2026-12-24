package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;

@Data
@Api(description = "기본 상품정보")
@Alias("viewBasicProdInfo")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ViewBasicProdInfo implements Serializable {
    private static final long serialVersionUID = -3408530404762866066L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품번호", required = true)
    private Long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품명", required = true)
    private String prodNm;

    @JsonProperty
    @ApiModelProperty(notes = "19금 제한여부 (Y:제한사용,N:제한미사용)")
    private String adultLimitYn;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 노출제한(N:평점+후기노출, P:평점만 노출)")
    private String reviewDisp;

    @JsonProperty
    @ApiModelProperty(notes = "레거시 딜 고유번호")
    private Long dealId;

    @JsonProperty
    @ApiModelProperty(notes = "레거시 옵션 일련번호")
    private Long optionId;
}
