package com.wemakeprice.escrow.common.dto.pg;

import com.wemakeprice.escrow.common.dto.admin.PgKind;
import lombok.Data;

@Data
public class PgSetWithdraw {
    //PG 구분 (INICIS, LGU, KCP)
    private PgKind pgKind;

    //위메프 주문번호
    private long mid;

    //결제수단 (CARD, VBANK, RBANK, PHONE)
    private String parentMethodCd;

    //취소구분 (전체:ALL, 부분:PART, 입금전 계좌반납:BEFORE)
    private String withdrawType;

    //PG 상점ID (INICIS:INIpayTest, LGU:L0000, KCP:K0000)
    private String pgMid;

    //PG 거래번호
    private String pgTid;

    //PG 주문번호
    private String pgOid;

    //취소사유
    private String withdrawReason;

    //부분취소 금액
    private String withdrawPrice;

    //잔액
    private String remainAmount;

    //구매자 이메일
    private String purchaseEmail;

    //구매자 휴대폰
    private String purchasePhone;

    //가상계좌 환불 계좌번호
    private String refundAcctNo;

    //가상계좌 환불 은행코드
    private String refundBankCd;

    //가상계좌 환불 예금주명
    private String refundAcctNm;

    //클레임 번호
    private long claimPaymentNo;
}
