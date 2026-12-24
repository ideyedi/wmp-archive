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
@Api(description = "액션에 대한 링크 정보 오브젝트")
public class ActionLink  implements Serializable {
    private static final long serialVersionUID = -3238304885873300643L;

    /**
     * 액션 타입 코드.
     * create, delete, update, read ...
     */
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "액션 타입 코드", required = true)
    private Integer code;

    /**
     * 액션 URI
     * /api/prod/{prodNo}/summary
     */
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "액션 URI", required = true)
    private String linkUri;

    /**
     * http method
     */
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "호출 시의 http method", required = true)
    private String method;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "타이틀 정보", required = true)
    private String title;

}
