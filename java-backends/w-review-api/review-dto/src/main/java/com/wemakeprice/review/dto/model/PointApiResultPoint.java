package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "포인트 API 호출 결과 - 각 세부 포인트 적립 결과")
public class PointApiResultPoint implements Serializable{
    private static final long serialVersionUID = -4780198429486458715L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "결과 코드", required = true)
    private String result;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "메시지", required = true)
    private String msg;

    @JsonProperty(value = "reserve_point_id", required = false)
    @ApiModelProperty(notes = "받은 포인트 ID", required = false)
    private Long reservePointId;

    @JsonProperty(value = "point_value", required = false)
    @ApiModelProperty(notes = "현재 포인트", required = false)
    private Integer pointValue;

    @JsonProperty(value = "point_expire_time", required = false)
    @ApiModelProperty(notes = "부여 포인트의 만료 기한", required = false)
    private String pointExpireTime;

    @JsonProperty(value = "m_id", required = true)
    @ApiModelProperty(notes = "mId", required = true)
    private Long mId;

    @JsonProperty(value = "deal_id", required = true)
    @ApiModelProperty(notes = "prodNo", required = true)
    private Long prodNo;

    @JsonProperty(value = "order_id", required = true)
    @ApiModelProperty(notes = "orderNo 주문번호", required = true)
    private Long orderNo;

    @JsonProperty(value = "reserve_point_type", required = true)
    @ApiModelProperty(notes = "적립 되는 포인트 타입", required = true)
    private Integer reservePointType;

    @JsonProperty(value = "reserve_point_value", required = true)
    @ApiModelProperty(notes = "적립 되는 포인트 값", required = true)
    private Integer reservePointValue;
}
