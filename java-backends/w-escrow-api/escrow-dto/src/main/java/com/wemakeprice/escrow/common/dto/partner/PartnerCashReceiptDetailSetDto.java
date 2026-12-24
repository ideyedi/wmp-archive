package com.wemakeprice.escrow.common.dto.partner;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PartnerCashReceiptDetailSetDto {
    @ApiModelProperty(value = "조회날짜", required = true, position = 1)
    private String schDate;
    @ApiModelProperty(value = "조회값", required = true, position = 2)
    private String schValue;
    @ApiModelProperty(value = "파트너번호", required = true, position = 3)
    private String schPartnerId;
    @ApiModelProperty(value = "사업자번호", required = true, position = 4)
    private String schPartnerNo;
}