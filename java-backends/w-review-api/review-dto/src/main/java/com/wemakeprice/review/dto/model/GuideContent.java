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
@Api(description = "게시 중단 정보")
public class GuideContent implements Serializable {
    private static final long serialVersionUID = -424597998219687398L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "제목", required = true)
    private String title;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "소제목", required = true)
    private String subTitle;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "게시 중단 이유 목록", required = true)
    private List<String> contents;

}
