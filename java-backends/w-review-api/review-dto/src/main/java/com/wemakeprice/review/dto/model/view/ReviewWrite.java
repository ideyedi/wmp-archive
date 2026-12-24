package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.WriteReviewData;
import com.wemakeprice.review.dto.model.DefaultJsonView;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2016. 7. 24..
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "리뷰 작성 뷰 반환 모델")
public class ReviewWrite extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = -3948367970248103019L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "리뷰 작성 뷰 데이터", required = true)
    private WriteReviewData data;

}
