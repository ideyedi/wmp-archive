package com.wemakeprice.escrow.common.dto.order;

import lombok.Data;

/**
 * Payment-api 응답결과 DTO
 */

@Data
public class OrderPaymentResponse {
    // 수신코드
    private String receiveCd;
    // 수신 메세지
    private String receiveMessage;
}
