package com.wemakeprice.escrow.support.sms.dto;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "핸드폰 인증 데이터")
public class SmsCertVerify {
    private Type type;
    @ApiModelProperty(notes = "발송 핸드폰 번호")
    private String mobile;
    @ApiModelProperty(notes = "인증번호")
    private String smsCertCode;
    @ApiModelProperty(notes = "인증토큰")
    private String smsCertToken;

    @ApiModelProperty(notes = "에러내용")
    private String title;
    @ApiModelProperty(notes = "상세내용")
    private String detail;
    @ApiModelProperty(notes = "mid")
    private long mid;
    @ApiModelProperty(notes = "templateCode")
    private String templateCode;

    public enum Type {
        AUTH, POINT
    }
}
