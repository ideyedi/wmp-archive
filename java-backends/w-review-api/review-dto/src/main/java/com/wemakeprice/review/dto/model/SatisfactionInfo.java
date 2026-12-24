package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 만족도 및 각 별점 당 구매후기 개수")
public class SatisfactionInfo implements Serializable {
    private static final long serialVersionUID = -135696266884546553L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 평점", required = true)
    private Float satisfaction;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 전체 개수", required = true)
    private Integer total;
}
