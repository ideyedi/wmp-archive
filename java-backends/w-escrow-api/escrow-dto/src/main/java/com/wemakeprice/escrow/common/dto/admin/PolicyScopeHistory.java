package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by shin on 2017. 5. 16..
 */
@Data
@Api(description = "결제정책 히스토리")
public class PolicyScopeHistory {
    @ApiModelProperty(notes = "kcp 배분률")
    private int policyScopeSeq;

    @ApiModelProperty(notes = "kcp 배분률")
    private String scopeType;

    @ApiModelProperty(notes = "kcp 배분률")
    private int ppolicyNo;

    @ApiModelProperty(notes = "kcp 배분률")
    private String scopeCd;

    @ApiModelProperty(notes = "kcp 배분률")
    private String methodCd;

    @ApiModelProperty(notes = "kcp 배분률")
    private String regId;

    @ApiModelProperty(notes = "kcp 배분률")
    private String regDt;
}
