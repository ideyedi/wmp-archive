package com.wemakeprice.escrow.common.dto.toss.product;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class TossProductPriceInfo {

    @Schema(description = "상품 ID", required = true)
    private String productId;

    @Schema(description = "옵션 목록", required = true)
    private List<TossProductPriceOption> selectedOptions;

    @Schema(description = "총 상품금액", required = true)
    private long price;
}
