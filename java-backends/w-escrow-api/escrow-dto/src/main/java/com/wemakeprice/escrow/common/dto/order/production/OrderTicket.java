package com.wemakeprice.escrow.common.dto.order.production;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * e티켓 주문정보 DTO
 */

@Data
public class OrderTicket {

    @ApiModelProperty(notes = "티켓주문번호(발급거래번호)", required= true)
    private long orderTicketNo;
    @ApiModelProperty(notes = "구매번호", required= true)
    private long purchaseNo;
    @ApiModelProperty(notes = "번들번호", required= true)
    private long bundleNo;
    @ApiModelProperty(notes = "주문번호", required= true)
    private long orderNo;
    @ApiModelProperty(notes = "주문옵션번호", required= true)
    private long orderOptNo;
    @ApiModelProperty(notes = "업체관리코드 (연동상품번호)", required= true)
    private String sellerOptCd;
    @ApiModelProperty(notes = "티켓코드 (발급시스템을 통해 부여 받은 e-Ticket 고유값)", required= true)
    private String ticketCode;
    @ApiModelProperty(notes = "티켓상태 : 미발급(T0) /  사용가능(T1) / 사용완료(T2) / 취소요청(T3) / 취소완료(T4) / 미사용환불(T5)", required= true)
    private String ticketStatus;
    @ApiModelProperty(notes = "유효기간 시작일", required= true)
    private String ticketValidStartDt;
    @ApiModelProperty(notes = "유효기간 종료일", required= true)
    private String ticketValidEndDt;
    @ApiModelProperty(notes = "티켓 사용일", required= true)
    private String ticketUsedDt;
    @ApiModelProperty(notes = "티켓 전송 횟수 (SMS 재전송 횟수)", required= true)
    private int ticketSendCnt;
    @ApiModelProperty(notes = "미사용 환불 적용율 : 0 ~ 100 / 1 부터 미사용환불대상", required= true)
    private int unusedRefundRate;
    @ApiModelProperty(notes = "발급타입 : D : 즉시발급 / R : 예약발급", required= true)
    private String issueType;
    @ApiModelProperty(notes = "발급상태 : 발급대기(I1) / 발급중(I2) / 발급완료(I3) / 발급취소(I4) / 발급실패(I8) / 취소실패(I9)", required= true)
    private String issueStatus;
    @ApiModelProperty(notes = "발급연동결과코드", required= true)
    private String issueResultCd;
    @ApiModelProperty(notes = "발급연동결과메세지", required= true)
    private String issueResultMsg;
    @ApiModelProperty(notes = "재발급 시도 횟수", required= true)
    private int issueRequestCnt;
    @ApiModelProperty(notes = "발급채널 (ticket_issue_channel_info.issue_channel)", required= true)
    private String issueChannel;
    @ApiModelProperty(notes = "발급예약일자 : 발급타입이 예약발급 인 경우 사용", required= true)
    private String issueReserveDt;
    @ApiModelProperty(notes = "발급일자", required= true)
    private String issueDt;
    @ApiModelProperty(value = "상품유형 (N:새상품, U:중고, R:리퍼, B:반품(리세일), O:주문제작, E:E티켓, L:지역상품)", required = true)
    private String prodType;
    @ApiModelProperty(value = "연동 유형 (INTERNAL:내부티켓, PARTNER:외부티켓, EXTERNAL:외부연동티켓, DIRECT:직접연동)", required = true)
    private String linkType;
    @ApiModelProperty(notes = "등록자아이디", required= true)
    private String regId;
    @ApiModelProperty(notes = "등록일시", required= true)
    private String regDt;
    @ApiModelProperty(notes = "변경자아이디", required= true)
    private String chgId;
    @ApiModelProperty(notes = "변경일시", required= true)
    private String chgDt;
}
