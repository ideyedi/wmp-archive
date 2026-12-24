package com.wemakeprice.escrow.common.dto.toss.cart;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class TossCartProduct {

    @Schema(description = "상품 ID", required = true)
    private final String productId;

    @Schema(description = "장바구니내 상품 노출순서 오름차순으로 정렬")
    private final Long order;

    @Schema(description = "썸네일 URL", required = true)
    private final String thumbnailUrl;

    @Schema(description = "판매자명")
    private final String brandName;

    @Schema(description = "상품명", required = true)
    private final String productName;

    @Schema(description = "상품옵션", required = true)
    private final List<TossCartProductOption> options;

    @Schema(description = "할인금액")
    private final long discountAmount;

    @Schema(description = "할인금액 (실제 구매시 product 단위로 적용되는 금액) ")
    private final long productDiscountAmount;

    @Schema(description = "상품상세페이지 링크", required = true)
    private final String detailPageUrl;

    @Schema(description = "카테고리")
    private final String category;

    @Schema(description = "하위 카테고리")
    private final String subCategory;

    @JsonIgnore
    private final long deliveryFee; // 배송비 (TossPriceInfoDeliveryFee 생성시 사용)

    @Builder
    public TossCartProduct(String productId, Long order, String thumbnailUrl, String brandName,
        String productName, List<TossCartProductOption> options, long discountAmount, long productDiscountAmount,
        String detailPageUrl, String category, String subCategory, long deliveryFee) {
        this.productId = productId;
        this.order = order;
        this.thumbnailUrl = thumbnailUrl;
        this.brandName = brandName;
        this.productName = productName;
        this.options = options;
        this.discountAmount = discountAmount;
        this.productDiscountAmount = productDiscountAmount;
        this.detailPageUrl = detailPageUrl;
        this.category = category;
        this.subCategory = subCategory;
        this.deliveryFee = deliveryFee;
    }
}
