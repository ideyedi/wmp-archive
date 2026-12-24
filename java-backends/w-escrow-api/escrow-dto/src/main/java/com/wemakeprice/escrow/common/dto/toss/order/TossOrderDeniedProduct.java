package com.wemakeprice.escrow.common.dto.toss.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TossOrderDeniedProduct {

    @Schema(description = "상품 ID", required = true)
    private String productId;

    @Schema(description = "주문불가 사유", required = true)
    private String reason;

    public static TossOrderDeniedProduct create(String productId, String reason) {
        return new TossOrderDeniedProduct(productId, reason);
    }
}
