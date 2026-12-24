package com.wemakeprice.escrow.common.dto.payment;

import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PgKind;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;

/**
 * Created by hoons on 2017. 4. 20..
 */
@Data
@Api(description = "결제-결제수단별정보")
public class Payment {

    @ApiModelProperty(notes = "결제 순번", required = true)
    private long paymentSeq;
    @ApiModelProperty(notes = "결제 번호")
    private long paymentNo;
    @ApiModelProperty(notes = "결제 수단", required = true)
    private ParentMethodCd parentMethodCd;
    @ApiModelProperty(notes = "상세결제수단코드", required = true)
    private String methodCd;
    @ApiModelProperty(notes = "결제 상태")
    private PaymentStatus paymentStatus;
    @ApiModelProperty(notes = "결제 금액", required = true)
    private long amount;
    @ApiModelProperty(notes = "포인트이력순번")
    private String pointHistoryNo;
    @ApiModelProperty(notes = "PG사")
    private PgKind pgKind;
    @ApiModelProperty(notes = "PG 상점아아디")
    private String pgMid;
    @ApiModelProperty(notes = "PG 거래 번호")
    private String pgTid;
    @ApiModelProperty(notes = "pg 연동용 임시 주문번호")
    private String pgOid;
    @ApiModelProperty(notes = "pg 가맹점번호")
    private String pgBizNo;
    @ApiModelProperty(notes = "승인결과")
    private String comment;
    @ApiModelProperty(notes = "승인코드")
    private String receiveCd;

    /** CARD */
    @ApiModelProperty(notes = "카드 번호")
    private String cardNo;
    @ApiModelProperty(notes = "카드할부기간")
    private Integer cardQuota;
    @ApiModelProperty(notes = "카드이자여부")
    private String cardInterestYn;
    @ApiModelProperty(notes = "카드이자여부")
    private String approvalNo;

    /** 현금 영수증 */
    @Getter(AccessLevel.NONE)
    @ApiModelProperty(notes = "현금영수증 발급 대상 여부")
    private Boolean cashReceiptAvailable;
    @ApiModelProperty(notes = "현금영수증요청번호")
    private String cashReceiptNo;
    @ApiModelProperty(notes = "영수증 용도 ( RP:개인소득공제용 / RS:사업자증빙용/ RN: 신청안함(자진발급)/ NO: 미발급)")
    private String cashReceiptUsage;
    @ApiModelProperty(notes = "현금영수증 요청타입 (M: 휴대폰번호/ C: 현금영수증 카드번호/ P:주민등록번호/ V: 사업자번호)")
    private String cashReceiptType;
    /** 가상 계좌 */
    @ApiModelProperty(notes = "가상계좌번호")
    private String vbankNo;
    @ApiModelProperty(notes = "가상계좌 예금주명")
    private String vbankDepositorNm;
    @ApiModelProperty(notes = "가상계좌 송금자명")
    private String vbankRemitterNm;
    @ApiModelProperty(notes = "무통장 만료 일시")
    private String vbankExpireDt;
    /** 모바일 */
    @ApiModelProperty(notes = "모바일 이통사")
    private String mobileCorp;
    @ApiModelProperty(notes = "휴대폰번호")
    private String mobileNo;
    @ApiModelProperty(notes = "모바일 결제사 코드(VNDN:다날/ VNDW: 다우기술/ VNMN: 모빌리언스)")
    private String mobileVanCd;
    @ApiModelProperty(notes = "요청일시")
    private String requestDt;
    @ApiModelProperty(notes = "완료일시")
    private String completedDt;
    @ApiModelProperty(notes = "문화비소득공제 여부")
    private String cultureCostYn;
    @ApiModelProperty(notes = "원더페이 결제수단")
    private String easyMethodCd;
    @ApiModelProperty(notes = "원더페이 상세 결제수단")
    private String easyMethodDetailCd;
    @ApiModelProperty(notes = "원더페이 PG 구분코드")
    private String easyMethodPgCd;
    @ApiModelProperty(notes = "등록자아이디")
    private String regId;
    @ApiModelProperty(notes = "등록일시")
    private String regDt;
    @ApiModelProperty(notes = "변경자아이디")
    private String chgId;
    @ApiModelProperty(notes = "변경일시")
    private String chgDt;
    @ApiModelProperty(notes = "결제속성")
    private String attr;
    @ApiModelProperty(notes = "청구할인 채널Id")
    private String directChannelId;

    public boolean isCashReceiptAvailable() {
        return this.cashReceiptAvailable == null || Boolean.TRUE.equals(this.cashReceiptAvailable);
    }
}
