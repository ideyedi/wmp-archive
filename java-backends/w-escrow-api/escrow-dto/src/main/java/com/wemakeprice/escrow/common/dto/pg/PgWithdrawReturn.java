package com.wemakeprice.escrow.common.dto.pg;

import lombok.Data;

@Data
public class PgWithdrawReturn {
    //PG 구분 (INICIS, LGU, KCP)
    private String pgKind;

    //위메프 주문번호
    private long mid;

    //취소구분 (전체:ALL, 부분:PART)
    private String withdrawType;

    //PG 거래번호
    private String pgTid;

    //PG 취소여부
    private String isSuccess;

    //PG 취소 결과코드
    private String receiveCd;

    //PG 취소 결과메시지
    private String receiveMessage;

    //PG 취소 일자
    private String withdrawDate;

    //PG 취소 시간
    private String withdrawTime;

    //
    private String receiptWithdrawNo;

    //
    private String flgRemit;

    //PG 부분취소시 재승인된 거래번호
    private String partPgTid;

    //PG 부분취소시 최종 결제금액
    private String partRemainsPrice;

    //PG 부분취소 금액
    private String partWithdrawPrice;

    //PG 부분취소, 재승인 구분값 (0:재승인, 1:부분취소)
    private String partType;

    //PG 부분취소시 부분취소 요청횟수
    private String partCnt;

    //PG 가맹점 주문번호
    private String pgOid;

    //클레임 번호
    private long claimPaymentNo;
}
