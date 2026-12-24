package com.wemakeprice.escrow.common.dto.benefit.discount;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.Collection;

@Data
public class DiscountOrderCardGetDto {
    private int discountNo;
    private String discountNm;
    private String discountKind;
    private String discountType;
    private int discountPrice;
    private int discountRate;
    private int discountMax;
    private int purchaseMin;
    private String issueStartDt;
    private String issueEndDt;
    private String applyScope;
    public String parentMethodCd;
    private String paymentMethod;
    public String paymentMethodNm;
    private int shareWmp;
    private int shareSeller;
    private int shareCard;
    private String chgDt;

    private ProductDiscountRates productDiscountRates;

    @JsonIgnore
    public ProductDiscountRates getProductDiscountRates() {
        if (productDiscountRates == null) {
            return ProductDiscountRates.empty();
        }
        return productDiscountRates;
    }

    @Deprecated
    public Collection<ProductDiscountRate> getProdNoList() {
        return getProductDiscountRates().values();
    }

    public ProductDiscountRate getProductDiscountRateByProductNo(long prodNo) {
        return getProductDiscountRates().getByProductNo(prodNo);
    }


    public boolean isApplicable(OrderCouponPaymentPolicy orderCouponPaymentPolicy) {
        return orderCouponPaymentPolicy.getMethodCd().contains(getPaymentMethod())
                || StringUtils.isEmpty(getPaymentMethod());
    }


}
