package com.wemakeprice.escrow.common.dto.order;

import lombok.Data;

/**
 * e티켓 관련 DTO
 */

@Data
public class TicketIssue {
    /** 파트너 e-Ticket 주문 가능여부 */
    private String isOrder;
    /** e-Ticket 연동업체 발급상태 (발급 일시중지의 경우도 N 으로 반환됩니다.) */
    private String isIssue;
    /** e-Ticket 발급연동 채널 */
    private String issueChannel;
}
