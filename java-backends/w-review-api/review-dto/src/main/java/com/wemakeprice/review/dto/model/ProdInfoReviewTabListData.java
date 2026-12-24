package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.SatisfactionInfo;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by khw on 2016. 7. 24..
 */
@Data
@Api(description = "상품 상세 구매후기 탭 구매후기 리스트")
public class ProdInfoReviewTabListData implements Serializable {
    private static final long serialVersionUID = -7938473533025370792L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 리스트", required = true)
    private ProdInfoReviewList reviewList;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체 평점 및 별점 별 구매후기 개수", required = true)
    private SatisfactionInfo satisfactionInfo;
}
