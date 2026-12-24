package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 28..
 */
@Data
@Api(description = "PC 에서 사용하는 페이징에 필요한 인자")
public class PcPaging implements Serializable{
    private static final long serialVersionUID = 6507756194351905068L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블럭 시작 번호", required = true)
    private Integer blockStart;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블럭 끝 번호", required = true)
    private Integer blockEnd;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "현재 페이지 - 1부터 시작", required = true)
    private Integer page;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "페이지당 게시물 수", required = true)
    private Integer limit;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체 게시물 수", required = true)
    private Integer totalCount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체 페이지 수", required = true)
    private Integer totalPage;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "다음 페이지로 이동하기 위한 링크 정보", required = true)
    private String nextUrl;

}
