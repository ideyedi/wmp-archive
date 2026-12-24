package com.wemakeprice.escrow.common.dto.toss.response;

import com.wemakeprice.escrow.common.dto.toss.order.TossOrderDeniedProduct;
import com.wemakeprice.escrow.common.dto.toss.price.TossPriceInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class TossOrderResponse implements TossResponseData {

    @Schema(description = "주문요청 결과타입 (SUCCESS/FAIL)", required = true)
    private final String orderResultType;

    @Schema(description = "주문 ID - 성공시 필수값")
    private final String orderId;

    @Schema(description = "주문금액정보 - 성공시 필수값")
    private final TossPriceInfo priceInfo; // 값을 보내지 않기로 협의함

    @Schema(description = "주문요청 실패 사유 - 실패시 필수값")
    private final String failReason;

    @Schema(description = "주문 불가능한 상품이 있을 경우에만 리턴")
    private final List<TossOrderDeniedProduct> deniedProducts;

    @Builder
    public TossOrderResponse(String orderResultType, String orderId,
        TossPriceInfo priceInfo, String failReason,
        List<TossOrderDeniedProduct> deniedProducts) {
        this.orderResultType = orderResultType;
        this.orderId = orderId;
        this.priceInfo = priceInfo;
        this.failReason = failReason;
        this.deniedProducts = deniedProducts;
    }
}
