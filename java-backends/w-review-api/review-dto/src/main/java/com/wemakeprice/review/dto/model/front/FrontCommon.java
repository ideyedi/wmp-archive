package com.wemakeprice.review.dto.model.front;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 8. 3..
 */
@Data
@Api(description = "프론트 API 에서 받아오는 정보 기본 정보 맵핑")
public class FrontCommon implements Serializable{
    private static final long serialVersionUID = -4426686565758051049L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "요청 결과 코드", required = true)
    private Integer status;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "메시지 타입", required = true)
    private String msgType;
}
