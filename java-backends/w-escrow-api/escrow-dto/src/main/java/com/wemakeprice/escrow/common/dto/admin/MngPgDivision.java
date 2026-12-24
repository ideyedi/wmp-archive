package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by shin on 2017. 3. 14..
 */
@Data
@Api(description = "PG 배분 관리")
public class MngPgDivision {

    @ApiModelProperty(notes = "순번")
    private int divSeq;

    @ApiModelProperty(notes = "관리명")
    private String divNm;

    @ApiModelProperty(notes = "플랫폼")
    private String platform;

    @ApiModelProperty(notes = "결제수단")
    private String parentMethodCd;

    @ApiModelProperty(notes = "결제수단코드")
    private String methodCd;

    @ApiModelProperty(notes = "결제수단명")
    private String methodNm;

    @ApiModelProperty(notes = "상세결제수단명")
    private String detailMethodNm;

    @ApiModelProperty(notes = "관리타입")
    private String mngType;

    @ApiModelProperty(notes = "lgu 배분률")
    private int lguRate;

    @ApiModelProperty(notes = "lgu 상점아이디")
    private String lguMid;

    @ApiModelProperty(notes = "inicis 배분률")
    private int inicisRate;

    @ApiModelProperty(notes = "inicis 상점아이디")
    private String inicisMid;

    @ApiModelProperty(notes = "kcp 배분률")
    private int kcpRate;

    @ApiModelProperty(notes = "kcp 상점아이디")
    private String kcpMid;

    @ApiModelProperty(notes = "kicc 배분률")
    private int kiccRate;

    @ApiModelProperty(notes = "kicc 상점아이디")
    private String kiccMid;

    @ApiModelProperty(notes = "원더페이 배분률")
    private int wonderRate;

    @ApiModelProperty(notes = "원더페이 상점아이디")
    private String wonderMid;

    @ApiModelProperty(notes = "적용 시작일시")
    private String applyStartDt;

    @ApiModelProperty(notes = "적용 종료일시")
    private String applyEndDt;

    @ApiModelProperty(notes = "사용여부")
    private String useYn;

    @ApiModelProperty(notes = "우선순위")
    private int priority;

    @ApiModelProperty(notes = "정책관리번호")
    private int ppolicyNo;

    @ApiModelProperty(notes = "등록자")
    private String regId;

    @ApiModelProperty(notes = "등록일시")
    private String regDt;

    @ApiModelProperty(notes = "수정자")
    private String chgId;

    @ApiModelProperty(notes = "수정일시")
    private String chgDt;

    private boolean popup;
}


