package com.wemakeprice.order.discount.coupon;

import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderCartGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteCoupon;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class LegacyCouponAdaptor {
    private CouponAdaptor couponAdaptor;
    private BenefitRequestFactory benefitRequestFactory;

    /**
     * 적용가능한 쿠폰조회 (결제수단 조건 포함)
     *
     * @throws Exception
     */
    public List<CouponOrderCartGetDto> getAvailableCartCoupons(CouponRequestForAvailable couponRequestForAvailable) {
        Map<String, RemoteCoupon> couponMap = couponAdaptor.getCartCoupons(benefitRequestFactory.create(couponRequestForAvailable.getBenefitForOrderSetDto()));
        //특정카드사 제한여부 설정
        //쿠폰 위메프페이 전용여부 & 결제정책 위메프페이 미포함 인 경우 쿠폰사용 제한
        OrderCouponPaymentPolicy paymentPolicy = couponRequestForAvailable.getOrderCouponPaymentPolicy();
        return couponMap.values().stream()
                .map(CouponDtoConverter::toCouponOrderCartGetDto)
                .filter(coupon -> coupon.isApplicable(paymentPolicy))
                .collect(Collectors.toList());
    }
}
