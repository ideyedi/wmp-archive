package com.wemakeprice.escrow.common.dto.benefit.coupon;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.order.discount.DiscountCalculateType;
import com.wemakeprice.order.discount.DiscountRule;
import lombok.Data;

@Data
public class CouponInfoCheckForOrderGetDto implements DiscountRule {
    private int couponNo;
    private long issueNo;
    private String applyType;
    private String discountType;
    private int discountPrice;
    private int discountRate;
    private int discountMax;
    private int purchaseMin;
    private int wmpChargeRate;
    private int sellerChargeRate;
    private int cardChargeRate;
    private int etcChargeRate;
    private String paymentMethod;
    private String isSupportWmp;
    private String isSupportWmpExcept;
    private String wpayYn;
    private String firstBuyLimit;

    @JsonIgnore
    @Override
    public DiscountCalculateType getDiscountCalculateType() {
        return DiscountCalculateType.fromCode(discountType);
    }
}
