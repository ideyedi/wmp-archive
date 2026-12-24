package com.wemakeprice.escrow.api.service.order.discount.coupon;

import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Component
public class AvailableProductCouponService {

    /**
     * 상품쿠폰영역, 배송비쿠폰영역을 분리
     * Front에서 사용가능한 형태로 변경
     * 주문 상품별 적용가능한 쿠폰을 추출
     */
    public AvailableProductCoupon getAvailable(OrderCoupon item, List<CouponOrderGetDto> coupons, OrderCouponPaymentPolicy orderCouponPaymentPolicy) {
        if (CollectionUtils.isEmpty(coupons)) {
            return new AvailableProductCoupon();
        }

        AvailableProductCoupon availableCoupon = new AvailableProductCoupon();
        for (CouponOrderGetDto targetCoupon : coupons) {
            //하나에 쿠폰정보를 여러 상품에서 사용하여 동일정보를 신규로 복사해서 가져간다.
            availableCoupon.add(getCloneAvailableCoupon(item, orderCouponPaymentPolicy, targetCoupon));
        }
        return availableCoupon;
    }

    private CouponOrderGetDto getCloneAvailableCoupon(OrderCoupon item, OrderCouponPaymentPolicy orderCouponPaymentPolicy, CouponOrderGetDto targetCoupon) {
        if (targetCoupon.isApplicable(orderCouponPaymentPolicy)) {
            CouponOrderGetDto coupon = (CouponOrderGetDto) targetCoupon.clone();
            //조건안됨 문구 처리 (최소구매금액 확인)
            //사용가능 쿠폰만 가져감.
            long discountPrice = CouponOrderGetDtoCalculator.calculate(coupon, item);
            if (discountPrice > 0) {
                //상품할인금액 계산
                coupon.setSalePriceDiscount(discountPrice);
                return coupon;
            }
        }
        return null;
    }
}
