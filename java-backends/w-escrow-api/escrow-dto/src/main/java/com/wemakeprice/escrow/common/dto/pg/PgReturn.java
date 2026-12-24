package com.wemakeprice.escrow.common.dto.pg;

import com.wemakeprice.escrow.common.dto.admin.PgKind;
import lombok.Data;

@Data
public class PgReturn {

    /** 공통 */
    //PG사 코드 (INICIS, KCP, KICC, LGU)
    private PgKind pgKind;

    //결제 상태
    private String paymentStatus;

    //수신코드
    private String receiveCd;

    //수신 메세지
    private String receiveMessage;

    //결제 방법(CARD, VBANK, RBANK, PHONE, EASY)
    private String parentMethodCd;

    //결제 금액
    private String price;

    //거래 번호
    private String pgTid;

    //PG 상점 아이디
    private String pgMid; // 추가됨.

    //pg 연동용 임시 주문번호
    private String pgOid;

    //pg 가맹점번호
    private String bizMallNo;

    /** 카드결제 */
    //카드 승인번호
    private String cardApprovalNo;

    //카드결제 할부기간
    private String cardQuota;

    //카드결제 유/무이자 여부
    private String cardInterestYn;

    //카드번호
    private String cardNo;

    //카드종류-신한카드, 삼성카드 외…
    private String paymentMethod;

    //부분취소 가능여부
    private String cardPartCancelYn;

    /** 가상계좌 */
    //입금계좌번호
    private String vbankReceivedNo;

    //입금은행코드
    private String vbankReceivedCd;

    //은행명
    private String vbankReceivedNm;

    //예금주명
    private String vbankDepositorNm;

    //입금자명
    private String vbankRemitterNm;

    //입금기한일
    private String vbankExpireDt;

    /** 실시간 계좌이체 */
    //입금은행코드
    private String rbankCd;

    //임금은행명
    private String rbankNm;

    //현금영수증 승인코드
    private String rbankCashReceiptResultCd;


    /** 모바일 결제 */
    //통신사
    private String mobilePayTelecom;

    //전화번호
    private String mobilePayCellphoneNo;

    //모바일결제사 코드 (VNDN:다날/ VNDW: 다우기술/ VNMN: 모빌리언스)
    private String mobileVanCd;  // 추가됨.

    //원더페이 상세결제수단
    private String easyMethodCd;

    /** 원더페이 */
    //PG코드 (KCP: K, TOSS: T)
    private String pgCode;

    //원더페이 하위 결제 수단 코드
    private String easyMethodDetailCd;
}
