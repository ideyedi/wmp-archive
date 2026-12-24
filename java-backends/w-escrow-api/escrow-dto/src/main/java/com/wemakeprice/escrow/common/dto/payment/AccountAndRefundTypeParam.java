package com.wemakeprice.escrow.common.dto.payment;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "환불계좌 및 환불수단 정보 등록을 위한 파라미터")
public class AccountAndRefundTypeParam {
    @ApiModelProperty(notes = "mid", required = true)
    private long mid;
    @ApiModelProperty(notes = "환불수단(ACCOUNT/POINT)", required = true)
    private String refundType;
    @ApiModelProperty(notes = "환불계좌등록여부", required = true)
    private boolean setAccount;
    @ApiModelProperty(notes = "은행코드")
    private String bankCode;
    @ApiModelProperty(notes = "은행명")
    private String bankName;
    @ApiModelProperty(notes = "계좌번호")
    private String accountNumber;
    @ApiModelProperty(notes = "예금주")
    private String userName;
}
