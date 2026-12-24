package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.Sorting;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "상품 상세 구매후기 리스트 정보")
public class ProdInfoReviewList implements Serializable {
    private static final long serialVersionUID = 4675535075997205845L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 상세 구매후기 리스트", required = true)
    private List<ProdInfoReviewTabInfo> list;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "페이징 정보", required = true)
    private MPaging paging;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "정렬 정보", required = true)
    private List<Sorting> sorting;

}
