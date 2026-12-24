package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Setter
@Getter
@Builder
@Api(description = "결제수단 혜택문구")
public class PaymentAdvantage {
    @ApiModelProperty(notes = "플랫폼(PC,MOBILE)", position = 1)
    private String platform;

    @ApiModelProperty(notes = "결제수단", position = 2)
    private String parentMethodCd;

    @ApiModelProperty(notes = "상세결제수단", position = 3)
    private String methodCd;

    @ApiModelProperty(notes = "혜택메세지1", position = 4)
    private String message1;

    @ApiModelProperty(notes = "혜택메세지2", position = 5)
    private String message2;

    @ApiModelProperty(notes = "혜택메세지3", position = 6)
    private String message3;
}



