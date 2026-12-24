package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 20..
 */
@Data
@Api(description = "알림 문구 타입 및 문구 내용")
public class Dialog implements Serializable {
    private static final long serialVersionUID = 7402664367845250389L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "문구 타입 코드", required = true)
    private Integer code;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "문구 제목", required = true)
    private String title;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "문구 내용", required = true)
    private String content;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "버튼 정보", required = true)
    private Button button;

}
