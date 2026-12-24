package com.wemakeprice.review.dto.model.front;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2016. 8. 3..
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "프론트 API 에서 받아오는 옵션 정보 최상위 맵핑")
public class OptionListData extends FrontCommon implements Serializable{
    private static final long serialVersionUID = 8796826353307635981L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "실제 사용할 data 정보", required = true)
    private OptionApiResponse data;

}
