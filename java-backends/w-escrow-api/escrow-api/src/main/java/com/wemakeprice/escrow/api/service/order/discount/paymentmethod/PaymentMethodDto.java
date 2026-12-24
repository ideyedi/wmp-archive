package com.wemakeprice.escrow.api.service.order.discount.paymentmethod;

import com.wemakeprice.escrow.common.model.YesNoType;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang.StringUtils;

@ToString
@EqualsAndHashCode(exclude = "paymentMethodNm")
@Getter
public class PaymentMethodDto {

    public static final String DEFAULT_PAYMENT_METHOD_NM = "선택 안함";

    private final String parentMethodCd;
    private final String paymentMethodCd;
    @Setter
    private String paymentMethodNm;
    private final String wpayYn;

    public PaymentMethodDto(String parentMethodCd, String paymentMethodCd, String wpayYn) {
        this.parentMethodCd = parentMethodCd;
        this.paymentMethodCd = paymentMethodCd;
        this.wpayYn = wpayYn;
    }

    private PaymentMethodDto(String parentMethodCd, String paymentMethodCd, String paymentMethodNm, String wpayYn) {
        if (StringUtils.isBlank(parentMethodCd)) {
            this.parentMethodCd = "";
            this.paymentMethodCd = "";
            this.paymentMethodNm = DEFAULT_PAYMENT_METHOD_NM;
            this.wpayYn = "";
        } else {
            this.parentMethodCd = parentMethodCd;
            this.paymentMethodCd = paymentMethodCd;
            this.paymentMethodNm = paymentMethodNm;
            this.wpayYn = YesNoType.isYes(wpayYn) ? wpayYn : "";
        }
    }

    public static PaymentMethodDto create() {
        return new PaymentMethodDto(null, null, null, null);
    }

    public static PaymentMethodDto create(CouponDiscount couponDiscount) {
        return new PaymentMethodDto(couponDiscount.getParentMethodCd(), couponDiscount.getPaymentMethod()
            , couponDiscount.getPaymentMethodNm(), couponDiscount.getWpayYn());
    }

    /*
     * wpayYn 제외하고, parentMethodCd, paymentMethod만 비교
     */
    public boolean equalsIgnoreWpayYn(PaymentMethodDto other) {
        if (other != this) {
            String thisParentMethodCd = this.parentMethodCd;
            String otherParentMethodCd = other.getParentMethodCd();
            if (thisParentMethodCd == null) {
                if (otherParentMethodCd != null) {
                    return false;
                }
            } else if (!thisParentMethodCd.equals(otherParentMethodCd)) {
                return false;
            }

            String thisPaymentMethodCd = this.paymentMethodCd;
            String otherPaymentMethodCd = other.getPaymentMethodCd();
            if (thisPaymentMethodCd == null) {
                return otherPaymentMethodCd == null;
            } else {
                return thisPaymentMethodCd.equals(otherPaymentMethodCd);
            }
        }

        return true;
    }

    /*
     * 현재 결제수단에서 사용 가능한 쿠폰인지 체크
     */
    public boolean available(CouponDiscount couponDiscount) {

        // 쿠폰에 결제수단이 적용되어있지 않으면 모든 결제수단에서 사용 가능
        if (StringUtils.isBlank(couponDiscount.getParentMethodCd())) {
            return true;
        }

        if (!this.parentMethodCd.equals(couponDiscount.getParentMethodCd())) {
            return false;
        }

        // 결제수단과 쿠폰의 결제수단이 다른 경우
        if (!this.paymentMethodCd.equals(couponDiscount.getPaymentMethod())) {
            // 위메프페이 제휴카드인 경우 일반 카드쿠폰도 사용 가능
            // 예) 결제수단이 위메프페이신한카드이면 신한카드 쿠폰도 사용 가능
            switch (this.paymentMethodCd) {
                case "W953":
                case "W954":
                    if (!"W130".equals(couponDiscount.getPaymentMethod())) {
                        return false;
                    }
                    break;

                case "W952":
                    if (!"W190".equals(couponDiscount.getPaymentMethod())) {
                        return false;
                    }
                    break;

                case "W956":
                    if (!"W010".equals(couponDiscount.getPaymentMethod())) {
                        return false;
                    }
                    break;

                default:
                    return false;
            }
        }

        // 위메프페이 전용 결제인 경우 위메프페이 전용 쿠폰 여부 상관없이 사용 가능
        if (YesNoType.isYes(this.wpayYn)) {
            return true;
        } else {
            return !YesNoType.isYes(couponDiscount.getWpayYn());
        }
    }
}
