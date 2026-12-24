package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 등록 후 반환 정보")
public class ReviewWriteData implements Serializable{
    private static final long serialVersionUID = 6628763368663704125L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 등록 후 메시지", required = true)
    private String message;
}
