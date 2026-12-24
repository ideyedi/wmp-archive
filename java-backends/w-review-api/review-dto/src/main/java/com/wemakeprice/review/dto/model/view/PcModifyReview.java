package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.DefaultJsonView;
import com.wemakeprice.review.dto.model.PcModifyReviewData;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@Api(description = "구매후기 수정 페이지 반환 정보 뷰")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class PcModifyReview extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = 3922048411092439303L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 수정 페이지 반환 정보 데이터", required = true)
    private PcModifyReviewData data;
}
