package com.wemakeprice.escrow.common.dto.payment;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "계좌정보")
public class AccountDto {
    @ApiModelProperty(notes = "은행코드")
    private String bankCode;
    @ApiModelProperty(notes = "은행명")
    private String bankName;
    @ApiModelProperty(notes = "계좌번호")
    private String accountNumber;
    @ApiModelProperty(notes = "예금주")
    private String userName;
}
