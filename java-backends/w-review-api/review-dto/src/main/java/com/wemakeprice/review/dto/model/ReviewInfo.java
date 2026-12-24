package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api("구매후기에 대한 SNS 공유 정보 반환.")
public class ReviewInfo extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = -6734204423432095013L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기에 대한 정보", required = true)
    private ReviewInfoDto data;

}
