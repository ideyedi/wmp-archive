package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 8. 14..
 */
@Data
@Api("공통코드를 반환")
@Alias("commonCodeResponse")
public class CommonCodeResponse implements Serializable{
    private static final long serialVersionUID = -5072925078396389732L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "공통코드", required = true)
    private Integer code;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "공통코드 설명", required = true)
    private String description;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "공통코드 상태값", required = true)
    private String display;

}
