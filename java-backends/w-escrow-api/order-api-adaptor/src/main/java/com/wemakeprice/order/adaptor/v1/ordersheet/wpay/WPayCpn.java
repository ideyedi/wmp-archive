package com.wemakeprice.order.adaptor.v1.ordersheet.wpay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class WPayCpn {
    /**
     * 쿠폰 코드
     */
    private String wcpnCd;


    /**
     * 쿠폰 최소 금액
     */
    private Long minPayAt;


    /**
     * 쿠폰 적용 대상 (payCd) ex)PACA,PABK , CCLG
     */
    private String condPayCdLst;


    /**
     * 쿠폰 적용 대상 (siteCd)
     */
    private String condSiteCdLst;


    /**
     * 쿠폰 적용 대상 (prdtCd)
     */
    private String condPrdtCdLst;


    /**
     * 헤더 표기 내용
     */
    private String hdrCtnt;


    /**
     * 꼬리말 표기 내용
     */
    private String tailCtnt;


    /**
     * 날짜 표기 내용
     */
    private String dateCtnt;


    /**
     * 쿠폰 금액
     */
    private Long wcpnAt;


    /**
     * 쿠폰 이미지
     */
    private String wcpnImg;


    /**
     * 쿠폰 사용가능 여부
     */
    private String useableYn;


    /**
     * 즉시할인 여부
     */
    private String imdlySleYn;


    /**
     * 즉시할인 키
     */
    private String imdlySleKey;


    /**
     * 상품번호리스트
     * ex) 1234,1344
     */
    private String condProdNoLst;


    /**
     * 쿠폰 구분
     */
    private WPayCpnType wcpnClsf;


    /**
     * 쿠폰사용금액 (요청시 payAt 을 전달했을 경우만)
     */
    private long cpnUseAt;


    /**
     * 비율할인 쿠폰일 경우 할인 비율
     */
    private int sleRate;
}
