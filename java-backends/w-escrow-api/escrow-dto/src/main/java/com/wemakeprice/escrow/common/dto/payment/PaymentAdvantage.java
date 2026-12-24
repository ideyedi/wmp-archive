package com.wemakeprice.escrow.common.dto.payment;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "결제수단 혜택문구")
public class PaymentAdvantage {

    @ApiModelProperty(notes = "플랫폼(PC,MOBILE)", position = 1)
    private String platform;

    @ApiModelProperty(notes = "결제수단", position = 2)
    private String parentMethodCd;

    @ApiModelProperty(notes = "상세결제수단", position = 3)
    private String methodCd;

    @ApiModelProperty(notes = "상세결제수단명", position = 4)
    private String methodNm;

    @ApiModelProperty(notes = "혜택메세지1", position = 5)
    private String message1;

    @ApiModelProperty(notes = "혜택메세지2", position = 6)
    private String message2;

    @ApiModelProperty(notes = "혜택메세지3", position = 7)
    private String message3;

    @ApiModelProperty(notes = "노출이미지", position = 8)
    private String imgUrlMobile;
}



