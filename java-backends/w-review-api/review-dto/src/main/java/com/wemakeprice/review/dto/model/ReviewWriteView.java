package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "구매후기 등록 후 반환 정보")
public class ReviewWriteView extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = -5126228128828272139L;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 등록 후 반환 정보")
    private ReviewWriteData data;
}
