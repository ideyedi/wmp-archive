package com.wemakeprice.escrow.support.shipping.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MonthAchievement {

    @ApiModelProperty(value = "월 구매 건수")
    private int monthlyPurchaseCount;
    @ApiModelProperty(value = "월 구매 금액")
    private long monthlyPurchaseAmount;

}
