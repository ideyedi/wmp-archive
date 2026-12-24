package com.wemakeprice.escrow.common.dto.order.production;

import lombok.Data;

@Data
public class OrderPromotion {
    private long seq;               // seqNo
    private long orderNo;           // 주문번호
    private String promotionType;   // 프로모션타입
    private String promotionId;     // 프로모션ID
    private String regDt;           // 등록일시
}
