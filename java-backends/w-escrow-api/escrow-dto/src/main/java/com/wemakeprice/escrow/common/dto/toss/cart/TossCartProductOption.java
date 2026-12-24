package com.wemakeprice.escrow.common.dto.toss.cart;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class TossCartProductOption {

    @Schema(description = "옵션 ID", required = true)
    private final String optionId; // 포맷 optNo-cartSeq

    @Schema(description = "옵션명", required = true)
    private final String optionName;

    @Schema(description = "선택수량", required = true)
    private final long quantity;

    @Schema(description = "잔여수량")
    private final Long remainingCount;

    @Schema(description = "품절여부", required = true)
    private final boolean soldout;

    @Schema(description = "풀필먼트 상품 여부", required = true)
    private final boolean fullfillment;

    @Schema(description = "할인전 옵션의 총 가격 (선택수량 반영)", required = true)
    private final long originalPrice;

    @Schema(description = "옵션의 총 가격 (선택수량 반영)", required = true)
    private final long price;

    @Schema(description = "옵션 개당 가격", required = true)
    private final long unitPrice;

    @Schema(description = "소수점 절사한 할인율 null 로 내려올 경우 토스에서 자체 계산")
    private final Float discountRate;

    @Schema(description = "해외배송 상품 여부", required = true)
    private final boolean internationalShip;

    @Builder
    public TossCartProductOption(String optionId, String optionName, long quantity, Long remainingCount,
        boolean soldout,
        boolean fullfillment, long originalPrice, long price, long unitPrice, Float discountRate,
        boolean internationalShip) {
        this.optionId = optionId;
        this.optionName = optionName;
        this.quantity = quantity;
        this.remainingCount = remainingCount;
        this.soldout = soldout;
        this.fullfillment = fullfillment;
        this.originalPrice = originalPrice;
        this.price = price;
        this.unitPrice = unitPrice;
        this.discountRate = discountRate;
        this.internationalShip = internationalShip;
    }
}
