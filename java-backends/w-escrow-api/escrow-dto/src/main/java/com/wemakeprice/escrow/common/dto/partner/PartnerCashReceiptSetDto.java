package com.wemakeprice.escrow.common.dto.partner;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PartnerCashReceiptSetDto {
    @ApiModelProperty(value = "조회시작 년", required = true, position = 1)
    private String schStartDtY;
    @ApiModelProperty(value = "조회시작 월", required = true, position = 2)
    private String schStartDtM;
    @ApiModelProperty(value = "조회종료 년", required = true, position = 3)
    private String schEndDtY;
    @ApiModelProperty(value = "조회종료 월", required = true, position = 4)
    private String schEndDtM;
    @ApiModelProperty(value = "조회값", required = true, position = 5)
    private String schValue;
    @ApiModelProperty(value = "파트너번호", required = true, position = 6)
    private String schPartnerId;
    @ApiModelProperty(value = "사업자번호", required = true, position = 7)
    private String schPartnerNo;
}