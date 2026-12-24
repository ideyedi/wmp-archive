package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 작성 페이지에서 사용하는 옵션 리스트")
public class WriteReviewOptionData implements Serializable {
    private static final long serialVersionUID = 1974313401503084497L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 리스트", required = true)
    private OrderOptionList orderOptionList;

}
