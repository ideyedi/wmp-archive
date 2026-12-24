package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 12. 15..
 */
@Data
@Api("구매후기 메뉴의 상단 대시보드 데이터 모델")
public class ReviewDashBoard implements Serializable {
    private static final long serialVersionUID = -4014686025943039613L;

    @JsonProperty
    @ApiModelProperty(notes = "당월 작성한 구매후기 개수")
    private int writeCount = 0;

    @JsonProperty
    @ApiModelProperty(notes = "당월 자신의 구매후기에 좋아요를 받은 개수")
    private int likeAcceptCount = 0;

}
