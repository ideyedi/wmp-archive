package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.DefaultJsonView;
import com.wemakeprice.review.dto.model.ReviewSeqInfo;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "마이페이지 구매후기 페이지 뷰 반환 모델")
public class ReviewModifyView extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = 8736592108613448998L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "api SEQ 정보", required = true)
    private ReviewSeqInfo data;
}
