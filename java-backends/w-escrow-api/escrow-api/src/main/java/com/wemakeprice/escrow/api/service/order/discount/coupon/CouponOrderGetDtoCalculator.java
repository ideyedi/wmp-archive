package com.wemakeprice.escrow.api.service.order.discount.coupon;

import com.wemakeprice.escrow.common.model.YesNoType;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponTypePolicy;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.ShipType;

public class CouponOrderGetDtoCalculator {

    public static long calculate(CouponOrderGetDto coupon, OrderCoupon order) {

        CouponTypePolicy couponTypePolicy = CouponTypePolicy.from(coupon.getCouponType());
        switch (couponTypePolicy) {
            case PROD:
                return ProductCouponCalculator.PROD.calculate(coupon, order);
            case SHIP:
                return ProductCouponCalculator.SHIP.calculate(coupon, order);
            default:
                return 0;
        }
    }

    private enum ProductCouponCalculator {
        /**
         * 상품쿠폰 제외 조건
         * 1.상품금액 >= 최소구매금액
         * 2.최소구매금액 : 0 (최소구매금액 제한없음)
         * 3.상품금액이 할인금액보다 클경우
         * 4.결제정책 적용여부 판단
         * 5.상품금액이 0원일경우
         */
        PROD {
            @Override
            long calculate(CouponOrderGetDto coupon, OrderCoupon order) {
                long salePriceSum = order.getTotalSalePrice();
                if (salePriceSum <= 0) {
                    return 0;
                }
                if (isNotSatisfiedMinimumPrice(coupon, salePriceSum)) {
                    return 0;
                }

                // TODO coupon.calculateDiscountPrice안에서 할인조건까지 포함하여 리턴하는 것으로 검토
                long discountPrice = coupon.calculateDiscountPrice(salePriceSum);
                if (salePriceSum < discountPrice) {
                    return 0;
                }
                return discountPrice;
            }
        },
        /**
         * 배송비쿠폰 로직
         * 1. 최소구매금액 <= 상품구매금액(묶음배송 포함)
         * 2. 최소구매금액 == 0 : 최소구매제한 없음
         * 3. 쿠폰유형 : SHIP만
         * 4. 상품배송비 금액 >= 배송비할인금액
         * 5. 특정결제수단이 지정된 배송비 쿠폰은 해당 결제정책관리에 포함이 된 경우만
         * 6. 상품에 배송유형이 FREE(무료)는 제외
         * 7. 차등수량 배송유형 상품에 원배송금액이 배송비쿠폰금액보다 작을경우 제외
         */
        SHIP {
            @Override
            long calculate(CouponOrderGetDto coupon, OrderCoupon order) {
                //조건부무료배송 이면서 구매금액이 조건부무료배송비 이상일경우는 대상쿠폰저장 제외
                if (isFreeCondition(order)) {
                    return 0;
                }

                if (isNotSatisfiedMinimumPrice(coupon, order.getShipSalePrice())) {
                    return 0;
                }

                long shipDiscountPrice = coupon.calculateDiscountPrice(order.getBasicShipFee());
                if (shipDiscountPrice > order.getBasicShipFee() || shipDiscountPrice > order.getShipFee()) {
                    return 0;
                }

                return shipDiscountPrice;
            }

            private boolean isFreeCondition(OrderCoupon order) {
                if (!YesNoType.isYes(order.getPrepaymentYn())) {
                    return true;
                }

                if (ShipType.FREE.getCode().equals(order.getShipType())) {
                    return true;
                }

                return ShipType.COND.getCode().equals(order.getShipType()) && order.getShipSalePrice() >= order.getFreeCondition();
            }
        };

        abstract long calculate(CouponOrderGetDto coupon, OrderCoupon order);

        private static boolean isNotSatisfiedMinimumPrice(CouponOrderGetDto coupon, long salePriceSum) {
            return coupon.getPurchaseMin() > salePriceSum && coupon.getPurchaseMin() != 0;
        }
    }
}
