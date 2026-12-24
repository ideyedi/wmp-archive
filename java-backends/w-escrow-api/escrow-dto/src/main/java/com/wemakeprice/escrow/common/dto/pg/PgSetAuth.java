package com.wemakeprice.escrow.common.dto.pg;

import com.wemakeprice.escrow.common.dto.admin.PgKind;
import lombok.Data;

@Data
public class PgSetAuth {
    private PgKind pgKind;

    //결과코드
    private String resultCode;

    //결과메시지
    private String resultMsg;

    //상점ID
    private String pgMid;

    //구매자명
    private String purchaseNm;

    //구매자 전화번호
    private String purchasePhone;

    //구매자 Email
    private String purchaseEmail;

    //결제금액
    private String pgAmount;

    //요청 결제수단
    private String parentMethodCd;

    //결제수단 상세코드
    private String methodCd;

    //주문번호
    private String pgOid;

    //리턴URL (인증결과수신 URL)
    private String returnUrl;

    //카드 포인트 사용여부
    private String isPoint;

    /** INICIS 데이터 */
    //인증 결과에 대한 위변조 검증값
    private String authToken;

    //승인요청 API URL
    private String authUrl;

    //망취소 API URL
    private String netCancelUrl;

    //승인 결과 확인 URL
    private String checkAckUrl;

    /** LGU 데이터 */
    //LGU 인증키
    private String lguPaykey;

    /** KCP 데이터 */
    //상품명
    private String prodNm;

    //인증결과 암호화 데이터
    private String encData;

    //인증결과 암호화 데이터
    private String encInfo;

    //카드 할부 개월수
    private String cardQuota;

    //ISP, V3D 구분
    private String cardPayMethod;

    //카드 포인트 사용여부
    private String cardPointUse;

    //ISP KVP PG 아이디
    private String kvpPgid;

    //ISP 카드 인증 암호화 데이터
    private String sessionKey;

    //ISP 카드 번호
    private String cardCd;

    //V3D 카드 유효기간
    private String expiryYy;

    //V3D 카드 유효기간
    private String expiryMm;

    //V3D CAVV
    private String cavv;

    //V3D XID
    private String xid;

    //V3D ECI
    private String eci;

    //V3D 카드번호 암호와 여부
    private String encCardnoYn;

    //V3D 암호화된 카드 번호
    private String cardEncNo;

    //가상계좌 입금자명
    private String ipgmNm;

    //가상계좌 입금은행
    private String ipgmBank;

    //가상계좌 입금예정일
    private String ipgmDt;

    //가상계좌 현금영수증 여부
    private String cashYn;

    //계좌이체 주문데이터 생성타입
    private String nonTxData;

    // 국민카드 플래그
    private String easyPayFlg;

    // 포인트 사용 금액
    private String cardUsePtMny;

    /** Kicc 데이터 */

    //PG거래 번호
    private String cno;

    //처리구분
    private String trCd;

    //인증구분
    private String reqType;

    private String kvpQuota;

    private String kvpNoint;

    private String cardNo;

    // KVP 카드코드
    private String kvpCardcode;

    // KVP 세션키
    private String kvpSessionKey;

    // KVP 암호화 전문
    private String kvpEncdata;

    // 상품금액
    private String productAmt;

    // 통신사 코드
    private String mobileCd;

    // 휴대폰 번호
    private String mobileNo;

    // 폰ID
    private String authId;

    // 인증번호
    private String billid;

    private String acntTxtype;
    private String acntAmt;
    private String kftcSerialno;

    //위메프 회원번호
    private long mid;

    private String clientVersion;

    //카드 사용금액 (총결제금액 - 쿠폰할인 금액)
    private String cardAmt;

    //쿠폰사용유무
    private String isCardCoupon;

    //쿠폰그룹ID
    private String cardCouponGid;

    //쿠폰번호
    private String cardCouponNo;

    //쿠폰금액
    private String cardCouponAmt;

    // 기타 데이터 (실결제금액 암호화)
    private String etc1;
}
