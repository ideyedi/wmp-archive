package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 26..
 */
@Data
@Api(description = "모바일 페이징 정보")
public class MPaging implements Serializable {
    private static final long serialVersionUID = -2868065454629004271L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "다음 페이지 호출 url", required = true)
    private String nextUrl;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체 개수", required = true)
    private Integer totalCount;

    @JsonProperty
    @ApiModelProperty(notes = "페이지 당 게시물", required = false)
    private Integer limit;

    @JsonProperty
    @ApiModelProperty(notes = "마지막 게시물 번호", required = false)
    private Long offset;

    @JsonProperty
    @ApiModelProperty(notes = "현재 페이지", required = false)
    private Integer page;
}
