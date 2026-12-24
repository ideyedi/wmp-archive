package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 모바일 앱에 공유하기 위한 정보를 담고 있는 링크 정보.
 * http://internal.example.com/display/API/link+spec
 */
@Data
@Api(description = "모바일 링크 정보.")
public class LinkData implements Serializable{
    private static final long serialVersionUID = 3242887754709517695L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "링크 타입", required = true)
    private int type;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "링크 image url", required = true)
    private String image;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "링크에 연결될 값", required = true)
    private String value;

    public LinkData(int type){
        this.type = type;
    }
}
