package com.wemakeprice.escrow.common.dto.toss.price;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TossPriceInfoDeliveryFee {

    @Schema(description = "판매자명", required = true)
    private String brandName;

    @Schema(description = "배송비", required = true)
    private long amount;

    public static TossPriceInfoDeliveryFee create(String brandName, long amount) {
        return new TossPriceInfoDeliveryFee(brandName, amount);
    }
}
