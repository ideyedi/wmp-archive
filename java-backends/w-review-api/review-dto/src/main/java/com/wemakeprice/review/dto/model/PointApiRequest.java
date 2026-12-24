package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api("포인트 API 호출 시 필요한 데이터")
public class PointApiRequest implements Serializable {
    private static final long serialVersionUID = -7381524907701271001L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "mId", required = true)
    private long mId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "부여 포인트 타입", required = true)
    private PointApiTypeCode pointApiTypeCode;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "paymentId", required = true)
    private Long paymentId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "prod_no", required = true)
    private Long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "review_seq", required = true)
    private Long reviewSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포인트 API 를 호출하여 결과로 받은 포인트 ID", required = true)
    private Long reservePointId;

}