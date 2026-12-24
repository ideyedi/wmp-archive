package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 24..
 */
@Data
@Alias("SatisfactionDbSelect")
@Api(description = "상품 별 구매후기 별 당 개수(DB SELECT)")
public class SatisfactionDbSelect implements Serializable{
    private static final long serialVersionUID = -7871763215582697685L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문 만족도", required = true)
    private Integer orderSatisfaction;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "해당 주문 만족도 개수", required = true)
    private Integer orderSatisfactionCnt;


}
