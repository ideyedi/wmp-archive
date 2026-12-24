package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.front.FrontCommon;

import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2016. 8. 22..
 */

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "금지단어 추출 용도")
public class WordBanList extends FrontCommon {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "금지단어 리스트", required = true)
    private List<StopwordModel> data;
}
