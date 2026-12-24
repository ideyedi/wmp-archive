package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "좋아요 반환 정보")
public class LikeInfo implements Serializable {
    private static final long serialVersionUID = 5223424097485552854L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 당 좋아요 개수", required = true)
    private Integer count;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "좋아요 적용 : true, 좋아요 취소 : false", required = true)
    private Boolean isAdded;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "적용된 구매후기 SEQ", required = true)
    private Long reviewSeq;

}
