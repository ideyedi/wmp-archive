package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "비즈 결과 데이터 셋")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class ReviewBizReviewDataPo {
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 내역 리스트", required = true)
    private List<Review> list;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "페이징", required = true)
    private PcPaging paging;

}
