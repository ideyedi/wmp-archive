package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 기본 정보")
public class ReviewSeqInfo implements Serializable{
    private static final long serialVersionUID = 4657851086273236982L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 SEQ(dataType Long)", required = true)
    private Long reviewSeq;
}
