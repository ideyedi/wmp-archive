package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * Created by shin on 2017. 4. 26..
 */
@Data
@Api(description = "결제 정책 관리")
public class PaymentPolicy {
    @ApiModelProperty(notes = "시퀀스")
    private int ppolicyNo;
    @ApiModelProperty(notes = "결제정책관리명")
    private String ppolicyNm;
    @ApiModelProperty(notes = "적용범위")
    private String applyScope;
    @ApiModelProperty(notes = "적용범위명")
    private String applyScopeNm;
    @ApiModelProperty(notes = "적용시작일시")
    private String applyStartDt;
    @ApiModelProperty(notes = "적용종료일시")
    private String applyEndDt;
    @ApiModelProperty(notes = "사용여부")
    private String useYn;
    @ApiModelProperty(notes = "포인트사용가능여부")
    private boolean isPoint;
    @ApiModelProperty(notes = "할부 사용가능여부")
    private boolean isInstallment;
    @ApiModelProperty(notes = "결제가능수단 안내 사용여부")
    private boolean isComment;
    @ApiModelProperty(notes = "무이자 사용여부")
    private boolean isFreeInterest;
    @ApiModelProperty(notes = "PG상점 설정 타입")
    private String pgDivisionType;
    @ApiModelProperty(notes = "우선순위")
    private int priority;
    @ApiModelProperty(notes = "등록자")
    private String regId;
    @ApiModelProperty(notes = "등록일")
    private String regDt;
    @ApiModelProperty(notes = "수정자")
    private String chgId;
    @ApiModelProperty(notes = "수정일")
    private String chgDt;
    @ApiModelProperty(notes = "적용대상리스트")
    private List<PaymentPolicyApply> paymentPolicyApplyList;
    @ApiModelProperty(notes = "결제수단노출리스트")
    private List<PaymentPolicyMethod> paymentPolicyMethodList;



    public String getPgDivisionNmType() {
        return pgDivisionType.equals("C") ? "PG카드할인" : pgDivisionType.equals("P") ? "PG배분" : "해당없음";
    }

}


