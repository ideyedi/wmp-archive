package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 마이페이지 > 구매후기 개수 체크용 주문 정보
 */
@Data
@Api(description = "주문 번호")
public class OnlyOrderNo implements Serializable {
    private static final long serialVersionUID = 7375413696435787809L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문번호 (DataType Long)", required = true)
    private Long orderNo;

    public OnlyOrderNo(Long orderNo) {
        this.orderNo = orderNo;
    }

    public OnlyOrderNo() {
    }
}
