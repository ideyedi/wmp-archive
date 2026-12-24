package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 포인트 API 호출 결과 테스트 용도.
 */
@Data
public class PointApiResponseTest implements Serializable {
    private static final long serialVersionUID = 2567953112994991839L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "결과 코드", required = true)
    private String result;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "메시지", required = true)
    private String msg;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "엑세스 키", required = true)
    private String encode_access_key;

    @JsonProperty(value = "result_point_list", required = true)
    @ApiModelProperty(notes = "포인트 부여 세부 항목에 대한 결과 리스트", required = true)
    private List<PointApiResultPoint> resultPointList;
}
