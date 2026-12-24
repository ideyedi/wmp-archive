package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.DefaultJsonView;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2016. 8. 9..
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "주문번호 별 구매후기 작성 상태 반환.")
public class OrderReviewView extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = -1797274490797034450L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문번호 별 구매후기 작성 상태", required = true)
    private List<OrderStatus> data;
}
