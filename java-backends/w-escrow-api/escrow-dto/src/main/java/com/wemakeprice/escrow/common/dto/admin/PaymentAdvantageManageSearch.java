package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "결제수단 혜택문구 관리")
public class PaymentAdvantageManageSearch {

    @ApiModelProperty(notes = "플랫폼(PC,MOBILE)", position = 1)
    private String schPlatform;

    @ApiModelProperty(notes = "결제수단", position = 2)
    private String schParentMethodCd;

    @ApiModelProperty(notes = "상세결제수단", position = 3)
    private String schMethodCd;

    @ApiModelProperty(notes = "상세결제수단명", position = 4)
    private String schMethodNm;

    @ApiModelProperty(notes = "적용시작일자", position = 5)
    private String schApplyStartDt;

    @ApiModelProperty(notes = "적용종료일자", position = 6)
    private String schApplyEndDt;

    @ApiModelProperty(notes = "사용여부", position = 7)
    private String schUseYn;
}


