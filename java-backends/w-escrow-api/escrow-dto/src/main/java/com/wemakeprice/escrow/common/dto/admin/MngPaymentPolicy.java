package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by shin on 2017. 5. 2..
 */
@Data
public class MngPaymentPolicy {
    @ApiModelProperty(notes = "순번")
    private int ppolicyNo;
    @ApiModelProperty(notes = "결제정책관리명")
    private String ppolicyNm;
    @ApiModelProperty(notes = "적용범위")
    private String applyScope;
    @ApiModelProperty(notes = "적용시작일시")
    private String applyStartDt;
    @ApiModelProperty(notes = "적용종료일시")
    private String applyEndDt;
    @ApiModelProperty(notes = "포인트사용가능여부")
    private boolean isPoint;
    @ApiModelProperty(notes = "할부 사용가능여부")
    private boolean isInstallment;
    @ApiModelProperty(notes = "결제수단안내 사용여부")
    private boolean isComment;
    @ApiModelProperty(notes = "무이자 사용여부")
    private boolean isFreeInterest;
    @ApiModelProperty(notes = "PG상점 설정 타입")
    private String pgDivisionType;
    @ApiModelProperty(notes = "우선순위")
    private int priority;
    @ApiModelProperty(notes = "사용여부")
    private String useYn;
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
    @ApiModelProperty(notes = "wonder 배분률")
    private int wonderRate;
    @ApiModelProperty(notes = "wonder 상점아이디")
    private String wonderMid;
    @ApiModelProperty(notes = "등록자")
    private String regId;
    @ApiModelProperty(notes = "등록일")
    private String regDt;
    @ApiModelProperty(notes = "수정자")
    private String chgId;
    @ApiModelProperty(notes = "수정일")
    private String chgDt;
    private String applyTarget;
    private String methodList;
    private String discountCardList;

}
