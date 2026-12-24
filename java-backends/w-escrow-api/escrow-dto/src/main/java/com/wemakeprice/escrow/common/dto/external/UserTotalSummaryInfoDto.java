package com.wemakeprice.escrow.common.dto.external;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "마이페이지 총 요약정보 조회 Dto")
public class UserTotalSummaryInfoDto {

    @ApiModelProperty(notes = "총 배송중 건수")
    private int shippingCount;

    @ApiModelProperty(notes = "총 포인트 잔액")
    private int myPoint;

    @ApiModelProperty(notes = "총 할인쿠폰 건수")
    private int myCouponCount;

    @ApiModelProperty(notes = "총 티켓 건수")
    private int ticketCount;

}
