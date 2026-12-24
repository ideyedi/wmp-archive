package com.wemakeprice.escrow.common.dto.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 안심번호 발급정보
 */

@Data
public class SafetyIssue {

    @ApiModelProperty(notes = "배송주소번호", required = true)
    private long shipAddrNo;
    @ApiModelProperty(notes = "구매번호", required = true)
    private long purchaseNo;
    @ApiModelProperty(notes = "묶음번호", required = true)
    private long bundleNo;
    @ApiModelProperty(notes = "안심번호 착신 전화번호 (발급요청 전화번호)", required = true)
    private String requestPhone;
    @ApiModelProperty(notes = "발급된 안심번호", required = true)
    private String issuePhone;
    @ApiModelProperty(notes = "안심번호발급 요청타입", required = true)
    private String issueType;
    @ApiModelProperty(notes = "안심번호발급 요청상태", required = true)
    private String issueStatus;
    @ApiModelProperty(notes = "응답실패 코드 - 안심번호 연동업체(sk텔링크) 실패코드", required = true)
    private String issueError;
    @ApiModelProperty(notes = "안심번호발급일자", required = true)
    private String issueDate;
    @ApiModelProperty(notes = "안심번호유효기간 (개발환경 : 발급시점 + 5분 / 운영환경 : 발급시점 + 3주)", required = true)
    private String expiredDate;
    @ApiModelProperty(notes = "안심번호발급요청일자", required = true)
    private String regDate;
    @ApiModelProperty(notes = "안심번호발급변경일자 (착신 전화번호 변경)", required = true)
    private String chg_date;
}