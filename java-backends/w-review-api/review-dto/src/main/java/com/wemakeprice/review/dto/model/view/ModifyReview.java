package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.ModifyReviewData;
import com.wemakeprice.review.dto.model.DefaultJsonView;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2016. 7. 25..
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "구매후기 수정 페이지 반환 정보 뷰")
public class ModifyReview extends DefaultJsonView implements Serializable{
    private static final long serialVersionUID = -7275279168048039409L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 수정 페이지 반환 정보 데이터", required = true)
    private ModifyReviewData data;
}
