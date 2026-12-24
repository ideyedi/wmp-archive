package com.wemakeprice.review.dto.model.front;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 8. 3..
 */
@Data
@Api(description = "프론트 API 에서 받아오는 옵션 정보 맵핑")
public class OptionApiResponse implements Serializable{
    private static final long serialVersionUID = -3982980559225429196L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 정보 리스트", required = true)
    private List<OptionData> options;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 정보 전체 카운트", required = true)
    private Integer totalCount;
}
