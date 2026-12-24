package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.EqualsAndHashCode;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "주문 정보")
@Alias("orderInfo")
public class OrderInfo extends OrderOption implements Serializable {
    private static final long serialVersionUID = 8392437500200723662L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문번호 (DataType Long)", required = true)
    private Long orderNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품명", required = true)
    private String prodNm;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 ID (DataType Long)", required = true)
    private Long prodNo;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "결제 번호 payment_id", required = true)
    private Long paymentId;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 합계 금액", required = true)
    private Integer totalAmount;

}
