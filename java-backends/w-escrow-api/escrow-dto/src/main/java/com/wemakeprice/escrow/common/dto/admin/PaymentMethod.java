package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by shin on 2017. 3. 15..
 */
@Data
@Api(description = "결제수단")
public class PaymentMethod {
    @ApiModelProperty(notes = "결제수단코드")
    private String methodCd;
    @ApiModelProperty(notes = "결제수단명")
    private String methodNm;
    @ApiModelProperty(notes = "상위 결제 수단코드")
    private String parentMethodCd;
    @ApiModelProperty(notes = "상위 결제 수단명")
    private String parentMethodNm;
    @ApiModelProperty(notes = "사용 결제수단 여부")
    private String lguCd;
    @ApiModelProperty(notes = "inicis 결제코드")
    private String inicisCd;
    @ApiModelProperty(notes = "kcp 결제코드")
    private String kcpCd;
    @ApiModelProperty(notes = "kicc 결제코드")
    private String kiccCd;
    @ApiModelProperty(notes = "wonder 결제코드")
    private String wonderCd;
    @ApiModelProperty(notes = "사용여부")
    private String useYn;
    @ApiModelProperty(notes = "플랫폼(PC,Mobile,전체)")
    private String platform;
    @ApiModelProperty(notes = "웹 노출 경로")
    private String imgUrl;
    @ApiModelProperty(notes = "모바일 노출 경로")
    private String imgUrlMobile;
    @ApiModelProperty(notes = "노출 순서")
    private int priority;
    @ApiModelProperty(notes = "등록자")
    private String regId;
    @ApiModelProperty(notes = "등록일")
    private String regDt;
    @ApiModelProperty(notes = "수정자")
    private String chgId;
    @ApiModelProperty(notes = "수정일")
    private String chgDt;
    @ApiModelProperty(notes = "최대할부개월수")
    private String maxInstallment;

    @ApiModelProperty(notes = "카드결제 종류(안심결제, ISP)")
    private String paymentKind;

    /** 무이자 관련 정보저장 **/
    private String wmpCardFree;
    private String inicisCardFree;
    private String kcpCardFree;
    private String lguCardFree;
    private String kiccCardFree;
    @ApiModelProperty(notes = "메인 노출 여부(Y:메인노출,N:하위노출)")
    private String parentDisplay;

    // 결제방식 노출 개선
    private String eventMessage; // 이벤트 메세지
    private String cardImgUrlMobile; // 카드 이미지 경로
}