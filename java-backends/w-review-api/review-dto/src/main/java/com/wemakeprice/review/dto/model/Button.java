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
@Api(description = "버튼 문구 정보")
public class Button implements Serializable {
    private static final long serialVersionUID = 1472291668192129643L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "YES/OK 문구", required = true)
    private String positiveName;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "NO/CANCEL 문구", required = true)
    private String negativeName;

}
