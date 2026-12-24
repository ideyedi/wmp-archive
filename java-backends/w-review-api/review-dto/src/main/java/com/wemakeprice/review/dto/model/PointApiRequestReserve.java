package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "포인트 API 호출 시 사용하는 각 포인트 상세 내역 리스트.")
public class PointApiRequestReserve implements Serializable{
    private static final long serialVersionUID = -7249165729277227523L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원 ID", required = true)
    private String m_id;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포인트 타입", required = true)
    private String point_type;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포인트 유효 기간", required = true)
    private String expire_time;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "부여 포인트", required = true)
    private String point_value;

    @JsonProperty(required = false)
    @ApiModelProperty(notes = "payment_id -> order_id 아님", required = false)
    private String order_id;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "prod_no", required = true)
    private String prod_no;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "포인트 상세 내역 문구", required = true)
    private String point_detail;
}
