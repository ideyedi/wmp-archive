package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.DefaultJsonView;
import com.wemakeprice.review.dto.model.PcWriteReviewData;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "리뷰 작성 뷰 반환 모델")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class PcReviewWrite extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = -8768471561137882891L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "마이페이지 구매후기 리스트", required = true)
    private PcWriteReviewData data;
}
