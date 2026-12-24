package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.MyPageReviewInfo;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "마이페이지 구매후기 목록")
public class PcMyPageReviewList implements Serializable {
    private static final long serialVersionUID = -830310301508165643L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "마이페이지 구매후기 리스트", required = true)
    private List<MyPageReviewInfo> list;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "페이징 정보", required = true)
    private PcPaging paging;

}

