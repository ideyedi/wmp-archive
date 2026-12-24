package com.wemakeprice.escrow.api.service.ticket;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class TicketIssueRequest {

    private final String mid; // 회원 번호

    private final Long purchaseNo; // 구매 번호

    private final Long bundleNo; // 배송 번호

    private final Long shipNo; // 내부 배송 번호

    private final Long prodNo; // 상품 번호

    private final String partnerId; // 파트너 ID

    private final String ticketType; // 티켓 타입 (E_TICKET/LOCAL_TICKET/WMP_POINT)

    private final String linkType; // 링크 타입 (EXTERNAL/INTERNAL/PARTNER/DIRECT)

    @Builder
    private TicketIssueRequest(String mid, Long purchaseNo, Long bundleNo, Long shipNo, Long prodNo
            , String partnerId, String ticketType, String linkType) {

        this.mid = mid;
        this.purchaseNo = purchaseNo;
        this.bundleNo = bundleNo;
        this.shipNo = shipNo;
        this.prodNo = prodNo;
        this.partnerId = partnerId;
        this.ticketType = ticketType;
        this.linkType = linkType;
    }
}
