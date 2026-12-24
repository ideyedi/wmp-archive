package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 8. 9..
 */
@Data
@Api("주문의 구매후기 작성 상태")
public class OrderStatus implements Serializable{
    private static final long serialVersionUID = 5983473402451975807L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문번호", required = true)
    private Long orderNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상태 코드 1 = 미작성, 2 = 작성", required = true)
    private Integer status;
}
