package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 24..
 */
@Data
@Api(description = "상태 정보")
public class Status implements Serializable{
    private static final long serialVersionUID = 3436698729006256309L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상태코드", required = true)
    private Integer code;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상태 값", required = true)
    private String description;

    public Status(){
        this.code = 200;
        this.description = "OK";
    }
}
