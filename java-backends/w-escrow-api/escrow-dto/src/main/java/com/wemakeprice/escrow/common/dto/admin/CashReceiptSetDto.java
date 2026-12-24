package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CashReceiptSetDto {

    @ApiModelProperty(value = "조회시작 일자", required = true, position = 1)
    private String schStartDt;
    @ApiModelProperty(value = "조회종료 일자", required = true, position = 1)
    private String schEndDt;
    @ApiModelProperty(value = "결제 수단(CARD: 카드, VBANK: 무통장입금, PHONE: 휴대폰결제, RBANK: 실시간계좌이체, EASY: 간편결제) ", required = true, position = 1)
    private String parentMethodCd;
    @ApiModelProperty(value = "고객 mid", required = true, position = 1)
    private String mId;
    private String noMemberOrderYn;
    @ApiModelProperty(value = "회원 여부(M:회원, N:비회원)", required = true, position = 1)
    private String schMemberType;
    @ApiModelProperty(value = "회원 번호", required = true, position = 1)
    private String schMemberValue;
    @ApiModelProperty(value = "비회원 타입(name:이름, phone:전화번호)", required = true, position = 1)
    private String schNonMemberKind;
    private String flagDt;
    private String flagNum;
    @ApiModelProperty(value = "조회값", required = true, position = 1)
    private String schValue;
}