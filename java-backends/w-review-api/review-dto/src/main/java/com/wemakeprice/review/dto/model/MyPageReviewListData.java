package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by khw on 2016. 7. 24..
 */
@Data
@Api(description = "마이페이지 > 구매후기 목록 리스트")
public class MyPageReviewListData implements Serializable {
    private static final long serialVersionUID = -2192545332898278723L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "마이페이지 구매후기 리스트", required = true)
    private MyPageReviewList reviewList;
}
