package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 27..
 */
@Data
@Api(description = "구매후기 페이지 뷰 데이터 API")
public class PcMyPageReivewViewData implements Serializable{
    private static final long serialVersionUID = -5995758008593064685L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "마이페이지 구매후기 리스트", required = true)
    private PcMyPageReviewList reviewList;

}
