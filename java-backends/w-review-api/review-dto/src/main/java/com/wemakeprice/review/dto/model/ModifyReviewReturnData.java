package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.Image;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 수정 완료 후 반환 데이터")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ModifyReviewReturnData implements Serializable{
    private static final long serialVersionUID = 6363984362103990997L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기내용", required = true)
    private String content;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "섬네일 이미지 정보", required = true)
    private Image thumbImage;
}
