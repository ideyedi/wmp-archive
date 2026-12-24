package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Collections;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * Created by dhyoo on 2017. 7. 10..
 */
@Data
@Api(description = "결제정책 - 검색 파라미터")
public class PaymentPolicyApplyMethod {
    @ApiModelProperty(notes = "정책관리 번호")
    private String ppolicyNo;
    @ApiModelProperty(notes = "결제정책구분")
    private String ppolicyType;
    @ApiModelProperty(notes = "정책관리 명")
    private String ppolicyNm;
    @ApiModelProperty(notes = "적용대상 범위")
    private String applyScope;
    @ApiModelProperty(notes = "적용시작일시")
    private String applyStart_dt;
    @ApiModelProperty(notes = "적용종료일시")
    private String applyEndDt;
    @ApiModelProperty(notes = "포인트 사용여부(1:사용,0:미사용)")
    private String isPoint;
    @ApiModelProperty(notes = "카드 할부 사용여부(1:사용,0:미사용)")
    private String isInstallment;
    @ApiModelProperty(notes = "결제수단 안내 사용여부(1:사용,0:미사용)")
    private String isComment;
    @ApiModelProperty(notes = "무이자 지원여부(1:지원,0:미지원)")
    private String isFreeInterest;
    @ApiModelProperty(notes = "PG상점 설정 타입")
    private String pgDivisionType;
    @ApiModelProperty(notes = "우선순위")
    private String priority;
    @ApiModelProperty(notes = "결제수단")
    private List<PaymentMethod> paymentMethod;
    @ApiModelProperty(notes = "핸드폰타입")
    private String osType;
    @ApiModelProperty(notes = "IOS제외버전")
    private String existsIos;
    @ApiModelProperty(notes = "플랫폼")
    private String platform;
    @ApiModelProperty(notes = "원더페이제외버전")
    private String existsWonder;
    @ApiModelProperty(notes = "무통장제외여부")
    private String exceptVBankYn;

    public List<String> getCardPaymentMethodList() {
        if (paymentMethod == null) {
            return Collections.emptyList();
        } else {
            return paymentMethod.stream()
                    .filter(p -> (p.getParentMethodCd().equals("CARD") || p.getParentMethodCd().equals("EASY")))
                    .map(PaymentMethod::getMethodCd).collect(toList());
        }
    }
}
