package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by KwakJaeeun on 2016. 8. 3..
 */
@Data
@Api(description = "구매후기 페이지 뷰 데이터 API")
public class MyPageListParam {
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원 mId", required = true)
    private Long mId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "limit offset", required = true)
    private Integer offset;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "페이지당 게시물 수", required = true)
    private Integer limit;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "현재 페이징", required = true)
    private Integer page;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "정렬 코드 - 1 : 평점순, 2 : 최신순 (default : 1)", required = true)
    private Integer sortCd = 1;

}
