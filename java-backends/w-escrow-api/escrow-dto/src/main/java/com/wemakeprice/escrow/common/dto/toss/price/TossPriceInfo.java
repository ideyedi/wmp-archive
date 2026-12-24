package com.wemakeprice.escrow.common.dto.toss.price;

import com.wemakeprice.escrow.common.dto.toss.product.TossProductPriceInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class TossPriceInfo {

    @Schema(description = "상품별 가격 정보", required = true)
    private final List<TossProductPriceInfo> productPriceInfo;

    @Schema(description = "할인 전 주문금액의 총합", required = true)
    private final long totalOriginalPrice;

    @Schema(description = "판매자별 배송비 내역", required = true)
    private final List<TossPriceInfoDeliveryFee> totalDeliveryFeeInfo;

    @Schema(description = "총 할인금액", required = true)
    private final long totalDiscountAmount;

    @Schema(description = "예상 쿠폰할인 금액", required = true)
    private final long expectCouponDiscountAmount;

    @Schema(description = "수수료", required = true)
    private final long fee;

    @Schema(description = "할인 후 주문금액의 총합", required = true)
    private final long totalPrice;

    @Builder
    public TossPriceInfo(
        List<TossProductPriceInfo> productPriceInfo, long totalOriginalPrice,
        List<TossPriceInfoDeliveryFee> totalDeliveryFeeInfo, long totalDiscountAmount, long expectCouponDiscountAmount,
        long fee, long totalPrice) {
        this.productPriceInfo = productPriceInfo;
        this.totalOriginalPrice = totalOriginalPrice;
        this.totalDeliveryFeeInfo = totalDeliveryFeeInfo;
        this.totalDiscountAmount = totalDiscountAmount;
        this.expectCouponDiscountAmount = expectCouponDiscountAmount;
        this.fee = fee;
        this.totalPrice = totalPrice;
    }
}
