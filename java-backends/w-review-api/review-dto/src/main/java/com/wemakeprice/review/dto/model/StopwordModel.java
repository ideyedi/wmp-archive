package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 8. 22..
 */
@Data
@Api(description = "금지단어 추출 내용")
@Alias("stopWordModel")
public class StopwordModel {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "금지단어 하나의 리스트에 포함되는 내용", required = true)
    private String keyword;

    public StopwordModel(String keyword) {
        this.keyword = keyword;
    }

    public StopwordModel() {
    }
}
