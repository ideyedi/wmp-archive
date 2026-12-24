package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.DefaultJsonView;
import com.wemakeprice.review.dto.model.MobileModifyReviewData;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@Api(description = "모바일앱 구매후기 수정 페이지 데이터 뷰")
@JsonInclude(Include.NON_DEFAULT)
public class MobileModifyReview extends DefaultJsonView implements Serializable {

    private static final long serialVersionUID = 4006287372904652255L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "모바일앱 구매후기 수정 페이지 데이터", required = true)
    private MobileModifyReviewData data;
}
