package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.ModifyReviewReturnData;
import com.wemakeprice.review.dto.model.DefaultJsonView;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "구매후기 수정 완료 후 반환 정보 뷰")
public class ModifyReviewReturnView extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = 8542692421901108689L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 수정 완료 후 반환 정보", required = true)
    private ModifyReviewReturnData data;
}
