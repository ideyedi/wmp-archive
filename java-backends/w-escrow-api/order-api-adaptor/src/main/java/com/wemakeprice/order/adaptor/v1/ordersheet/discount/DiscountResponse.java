package com.wemakeprice.order.adaptor.v1.ordersheet.discount;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.ObjectUtils;

import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class DiscountResponse {

    @ApiModelProperty(notes = "상품 할인 목록")
    private List<DiscountBundle> discountBundles;

    @ApiModelProperty(notes = "장바구니 쿠폰 목록")
    private List<CouponDiscount> cartDiscounts;

    @ApiModelProperty(notes = "결제수단고정쿠폰 methodcd목록")
    private List<String> paymentCouponMethodCd;

    @ApiModelProperty(notes = "사용가능 쿠폰갯수")
    private long couponCount;

    private List<ChargeDiscountResponse> chargeDiscountList;

    @ApiModelProperty(notes = "결제수단별 최적 할인 쿠폰")
    private List<PaymentMethodDiscountResponse> paymentMethodDiscountList;


    public void addPaymentCouponMethodCd(List<String> methodCdList) {
        if (ObjectUtils.isEmpty(paymentCouponMethodCd)) {
            paymentCouponMethodCd = methodCdList;
        } else {
            paymentCouponMethodCd.addAll(methodCdList);
        }
    }

    public List<DiscountBundle> getDiscountBundles() {
        return discountBundles == null ? Collections.emptyList() : discountBundles;
    }

    public List<CouponDiscount> getCartDiscounts() {
        return cartDiscounts == null ? Collections.emptyList() : cartDiscounts;
    }
}
