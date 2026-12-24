package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.DefaultJsonView;
import com.wemakeprice.review.dto.model.MobileWriteReviewData;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "모바일앱 구매후기 작성 페이지 초기화 객체 모델")
public class MobileWriteReview extends DefaultJsonView implements Serializable {

    private static final long serialVersionUID = 616077608624523380L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "모바일앱 구매후기 작성 초기화 데이터", required = true)
    private MobileWriteReviewData data;
}
