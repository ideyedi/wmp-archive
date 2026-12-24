package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "주문에 대한 옵션 정보")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class OrderOption implements Serializable {
    private static final long serialVersionUID = -3585903174201337982L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 번호 (DataType Long)", required = true)
    private Long optNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문 옵션 번호 (DataType Long)", required = true)
    private Long orderOptNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 명", required = true)
    private String optTitle;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 ID", required = true)
    private Long prodNo;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    @JsonProperty
    @ApiModelProperty(notes = "옵션 합계 금액")
    private Integer totalAmount;

}
