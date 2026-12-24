package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "포인트 API 호출 결과")
public class PointApiResponse implements Serializable{
    private static final long serialVersionUID = 5960333131737090480L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "결과 코드", required = true)
    private String result;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "메시지", required = true)
    private String msg;

    @JsonProperty(value = "encode_access_key", required = true)
    @ApiModelProperty(notes = "access_key 신청했을 경우의 access_key", required = true)
    private String encodeAccessKey;

    @JsonProperty(value = "result_point_list", required = true)
    @ApiModelProperty(notes = "포인트 부여 세부 항목에 대한 결과 리스트", required = true)
    private List<PointApiResultPoint> resultPointList;

}
