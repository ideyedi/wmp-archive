package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.WriteReviewOptionData;
import com.wemakeprice.review.dto.model.DefaultJsonView;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "리뷰 작성 시에 옵션 페이징만을 위한 뷰")
public class ReviewWriteOptionList extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = 4010970103494223547L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "리뷰 작성 시의 옵션 리스트 데이터", required = true)
    private WriteReviewOptionData data;
}
