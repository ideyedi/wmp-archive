package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "PG상점ID 관리")
public class MngPgMidManage {
    @ApiModelProperty(notes = "PG사 발급한 상점아이디")
    private String pgMid;

    @ApiModelProperty(notes = "PG사 ( LGU, KCP, KICC, INICIS )")
    private String pgKind;

    @ApiModelProperty(notes = "사용 여부(Y,N)")
    private String isUse;

    @ApiModelProperty(notes = "비고")
    private String comment;

    @ApiModelProperty(notes = "등록자ID")
    private String regId;

    @ApiModelProperty(notes = "등록일시")
    private String regDt;

    @ApiModelProperty(notes = "수정자ID")
    private String chgId;

    @ApiModelProperty(notes = "수정일시")
    private String chgDt;
};


