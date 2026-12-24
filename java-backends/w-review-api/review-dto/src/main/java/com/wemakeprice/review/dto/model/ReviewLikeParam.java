package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by KwakJaeeun on 2016. 8. 5..
 */
@Data
@Api(description = "구매후기 좋아요 등록/취소 파라미터")
public class ReviewLikeParam {
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 SEQ(dataType Long)", required = true)
    private Long reviewSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원 mId", required = true)
    private Long mId;
}
