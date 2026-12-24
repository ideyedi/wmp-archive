package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 24..
 */
@Data
@Api(description = "신고하기 작성 정보")
public class Declaration implements Serializable{
    private static final long serialVersionUID = -3621796506122849149L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "신고하기 내용 최대 길이", required = true)
    private Integer max;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "신고하기 옵션 항목", required = true)
    private List<ReportType> reportTypes;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "대표 이미지 url", required = true)
    private String defaultText;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "신고하기 창 제목", required = true)
    private String title;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "신고하기 창 소제목", required = true)
    private String subTitle;


}
