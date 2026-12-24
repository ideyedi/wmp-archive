package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Api(description = "평점별 부가 문구")
public class SatisfactionTitle {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "평점", required = true)
    private Integer point;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "평점의 부가 문구")
    private String title;
}
