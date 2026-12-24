package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.ActionLink;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by we on 2016. 7. 24..
 */
@Data
@Api(description = "상품상세 추가 필드 정보")
public class ProdAddInfo implements Serializable{
    private static final long serialVersionUID = -2936521087543077284L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 전체 개수", required = true)
    private Integer count;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문 만족도", required = true)
    private Float orderSatisfaction;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "가능한 액션 리스트", required = true)
    private List<ActionLink> actionLinkList;

}
