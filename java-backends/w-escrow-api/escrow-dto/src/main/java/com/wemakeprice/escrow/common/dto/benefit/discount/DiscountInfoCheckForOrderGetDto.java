package com.wemakeprice.escrow.common.dto.benefit.discount;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.order.discount.DiscountCalculateType;
import com.wemakeprice.order.discount.DiscountRule;
import lombok.Data;

@Data
public class DiscountInfoCheckForOrderGetDto implements DiscountRule {
    private int discountNo;
    private String discountKind;
    private String discountType;
    private int discountPrice;
    private int discountRate;
    private int discountMax;
    private int purchaseMin;
    private int wmpChargeRate;
    private int sellerChargeRate;
    private int cardChargeRate;
    private String provider;
    private String paymentMethod;
    private Long channelId;
    private String isSupportWmp;
    private String isSupportWmpExcept;

    @JsonIgnore
    @Override
    public DiscountCalculateType getDiscountCalculateType() {
        return DiscountCalculateType.fromCode(discountType);
    }
}
