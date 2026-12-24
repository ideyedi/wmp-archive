package com.wemakeprice.review.dto.model;

import io.swagger.annotations.Api;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api("비즈 검색 결과 반환을 위한 뷰")
public class ReviewBizReviewListView extends DefaultJsonView implements Serializable{
    private static final long serialVersionUID = 4522123089033484523L;

    private ReviewBizReviewDataPo data;
}
