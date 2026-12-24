package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "결제수단 혜택문구 관리")
public class PaymentAdvantageManage {
    @ApiModelProperty(notes = "결제수단 혜택문구 관리번호", position = 1)
    private long paymentAdvantageNo;

    @ApiModelProperty(notes = "플랫폼(PC,MOBILE)", position = 2)
    private String platform;

    @ApiModelProperty(notes = "결제수단", position = 3)
    private String parentMethodCd;

    @ApiModelProperty(notes = "결제수단명", position = 4)
    private String parentMethodNm;

    @ApiModelProperty(notes = "상세결제수단", position = 5)
    private String methodCd;

    @ApiModelProperty(notes = "상세결제수단명", position = 6)
    private String methodNm;

    @ApiModelProperty(notes = "혜택메세지1", position = 7)
    private String message1;

    @ApiModelProperty(notes = "혜택메세지2", position = 8)
    private String message2;

    @ApiModelProperty(notes = "혜택메세지3", position = 9)
    private String message3;

    @ApiModelProperty(notes = "적용시작일자", position = 10)
    private String applyStartDt;

    @ApiModelProperty(notes = "적용종료일자", position = 11)
    private String applyEndDt;

    @ApiModelProperty(notes = "사용여부", position = 12)
    private String useYn;

    @ApiModelProperty(notes = "등록자ID", position = 13)
    private String regId;

    @ApiModelProperty(notes = "수정자ID", position = 14)
    private String chgId;

    @ApiModelProperty(notes = "등록일자", position = 15)
    private String regDt;

    @ApiModelProperty(notes = "수정일자", position = 16)
    private String chgDt;
}



