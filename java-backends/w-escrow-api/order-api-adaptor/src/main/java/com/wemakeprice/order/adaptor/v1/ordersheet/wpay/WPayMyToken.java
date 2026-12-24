package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class WPayMyToken {
    /**
     * 토큰 ID
     */
    private String tokenId;

    /**
     * 카드번호/계좌번호 (9420-****-****-3841)
     */
    private String tokenName;


    /**
     * PG 구분 코드 (KCP : K / TOSS : T / PAYLETTER : L)
     */
    private String pgCd;


    /**
     * 결제수단
     */
    private String payMethod;


    /**
     * 금융사 코드 ex)CCLG
     */
    private String financeCompanyCd;


    /**
     * 금융사 한글명 ex)신한카드
     */
    private String korFinanceCompanyName;


    /**
     * 토큰 생성시각
     */
    private String tokenCreateDate;


    /**
     * 제품코드 (위메프페이 카드 구분)
     */
    private String productCd;


    /**
     * 은행 코드 (우리 BC카드 구분)
     */
    private String detailCompanyCd;


    /**
     * 휴대폰 인증키
     */
    private String easyKey;


    /**
     * 휴대폰 인증키
     */
    private String userAuthKey;


    /**
     * 마지막 결제 시각
     */
    private long payDate;


    /**
     * 위메프페이 카드 (위메프페이 신한카드 신용 : BE2BNB / 위메프페이 신한카드 체크 : BE3BNC)
     */
    private String wpayCardType;


    /**
     * 전체 이미지 URL
     */
    private String imgUrl;


    /**
     * 상단 이미지 URL
     */
    private String minImgUrl;


    /**
     * 카드사 포인트 사용 가능 여부 (카드사 포인트 사용 가능 : Y)
     */
    private String cardPointUse;


    /**
     * 현금 영수증 선택 가능 유무
     */
    private String cashReceiptAvailable;


    /**
     * 토큰 타입 (2020.11.10 카카오뱅크 카드 연동으로 추가)
     */
    private String tokenType;

}
