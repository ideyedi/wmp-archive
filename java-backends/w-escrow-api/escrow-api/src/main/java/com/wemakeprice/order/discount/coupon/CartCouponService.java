package com.wemakeprice.order.discount.coupon;

import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderCartGetDto;
import com.wemakeprice.order.discount.coupon.temp.CouponRequestContext;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.CART_DISCOUNT_APPLY_PRICE;

@AllArgsConstructor
@Component
public class CartCouponService {
    private LegacyCouponAdaptor couponAdaptor;

    public List<CouponOrderCartGetDto> getCoupons(CouponRequestContext couponRequestContext) throws Exception {

        List<CouponOrderCartGetDto> availableCoupons = couponAdaptor.getAvailableCartCoupons(CouponRequestForAvailable.create(couponRequestContext));
        return availableCoupons.stream()
                .filter(c -> applicable(couponRequestContext, c))
                .collect(Collectors.toList());
    }


    /**
     * 장바구니 쿠폰 조회
     * 장바구니 쿠폰 할인금액 계산
     * 서버에서 계산은 상품판매가*수량 - (장바구니쿠폰 할인액(율)) = 장바구니할인금액
     * 즉시할인 금액적용은 주문서 페이지에서 추가로 처리함.
     */
    private boolean applicable(CouponRequestContext couponRequestContext, CouponOrderCartGetDto cartCpn) {
        /**
         * 장바구니 쿠폰 제외기준
         * 1.결제수단정책 적용된 쿠폰은 결제수단 신용카드가 있는 쿠폰만
         * 2.장바구니할인대상 상품에 합계금액이 0원이상인 쿠폰만
         * 3.상품총금액이 500원 미만일경우 적용대상에서 제외
         */

        //장바구니쿠폰 대상금액 합산
        long totalSalePrice = couponRequestContext.getTotalSalePrice(cartCpn.getProdNoList());
        if (totalSalePrice < CART_DISCOUNT_APPLY_PRICE) {
            return false;
        }

        if (cartCpn.getPurchaseMin() != 0 && cartCpn.getPurchaseMin() > totalSalePrice) {
            return false;
        }

        long couponDiscountPrice = cartCpn.calculateDiscountPrice(totalSalePrice);
        return totalSalePrice >= couponDiscountPrice && couponDiscountPrice > 0;
    }
}
