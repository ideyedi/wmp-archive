package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by shin on 2017. 4. 26..
 */
@Data
@Api(description = "결제 정책 관리 - 적용결대상")
public class PaymentPolicyApply {
    @ApiModelProperty(notes = "시퀀스")
    private int papplySeq;

    @ApiModelProperty(notes = "결제 정책 번호")
    private int ppolicyNo;

    @ApiModelProperty(notes = "적용 대상 명")
    private String applyNm;

    @ApiModelProperty(notes = "적용 대상 코드")
    private String applyCd;

    @ApiModelProperty(notes = "우선순위")
    private int priority;

    @ApiModelProperty(notes = "등록자")
    private String regId;

    @ApiModelProperty(notes = "등록일시")
    private String regDt;

}


