package com.wemakeprice.escrow.common.dto.payment;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "환불계좌번호가 유효한지 확인")
public class BankAccountVerifyParam {
    @ApiModelProperty(notes = "환불 계좌번호", required = true)
    private String bankAccount;
    @ApiModelProperty(notes = "예금주", required = true)
    private String depositor;
    @ApiModelProperty(notes = "은행코드", required = true)
    private String bankCd;
    @ApiModelProperty(notes = "환불체크여부", required = true)
    private Boolean showRefundAccount;
    @ApiModelProperty(notes = "인증여부", required = true)
    private String isBankRefund;
    @ApiModelProperty(notes = "은행명", required = true)
    private String bankName;
    @ApiModelProperty(notes = "환불 계좌번호", required = true)
    private String accountNumber;
    @ApiModelProperty(notes = "mid", required = true)
    private long mid;
    @ApiModelProperty(notes = "등록을 위한 예금주", required = true)
    private String userName;
}
