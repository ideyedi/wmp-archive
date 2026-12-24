package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MassEstimateOfferSearch {

    @ApiModelProperty(value = "회원아이디",  position = 1)
    private String schUserId;
    @ApiModelProperty(value = "상호명",  position = 2)
    private String schCompanyNm;
    @ApiModelProperty(value = "담당자명",  position = 3)
    private String schManagerNm;
    @ApiModelProperty(value = "신청시작일", required = true, position = 4)
    private String schRegStartDt;
    @ApiModelProperty(value = "신청종료일", required = true, position = 5)
    private String schRegEndDt;
    @ApiModelProperty(value = "신청번호",  position = 6)
    private long schOfferNo;
    
}