package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 25..
 */
@Data
@Api(description = "소팅 정보")
public class Sorting implements Serializable{
    private static final long serialVersionUID = -7778651648099052137L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "정렬코드", required = true)
    private String sortCd;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "정렬 파라미터 값", required = true)
    private String content;

}
