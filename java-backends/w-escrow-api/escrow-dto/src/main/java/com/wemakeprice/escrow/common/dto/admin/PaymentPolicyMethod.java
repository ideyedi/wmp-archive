package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by shin on 2017. 4. 27..
 */
@Data
@Api(description = "결제 정책 관리 - 적용결제수단")
public class PaymentPolicyMethod {
    @ApiModelProperty(notes = "순번")
    private int pmethodSeq;

    @ApiModelProperty(notes = "결제 정책 번호")
    private int ppolicyNo;

    @ApiModelProperty(notes = "부모 결제수단 코드")
    private String parentMethodCd;

    @ApiModelProperty(notes = "결제수단 이름")
    private String methodNm;

    @ApiModelProperty(notes = "결제수단 코드")
    private String methodCd;

    @ApiModelProperty(notes = "등록자")
    private String regId;

    @ApiModelProperty(notes = "등록일시")
    private String regDt;
}

