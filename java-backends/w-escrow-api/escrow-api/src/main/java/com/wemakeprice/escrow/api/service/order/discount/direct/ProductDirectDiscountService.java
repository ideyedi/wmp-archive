package com.wemakeprice.escrow.api.service.order.discount.direct;

import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.api.service.order.discount.OrderDiscountRequest;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitRequest;
import com.wemakeprice.escrow.support.discount.RemoteDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DirectDiscountType;
import com.wemakeprice.order.discount.coupon.DiscountDtoConverter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ProductDirectDiscountService {

    private static final List<String> DIRECT_DISCOUNT_TYPES = DirectDiscountType.codes();

    private final CouponAdaptor couponAdaptor;
    private final BenefitRequestFactory benefitRequestFactory;

    /**
     * 상품/제휴 즉시할인정보 주입
     */
    public void injectCoupons(OrderDiscountRequest request) {
        injectCoupons(request.getItems(), request.getBenefitForOrderSetDto());
    }

    void injectCoupons(List<OrderCoupon> items, BenefitForOrderSetDto benefitForOrderSetDto) {
        RemoteBenefitRequest benefitRequest = benefitRequestFactory.create(benefitForOrderSetDto);
        Map<String, RemoteDiscount> directDiscountMap = couponAdaptor.getProdDiscount(benefitRequest);

        for (OrderCoupon orderItem : items) {
            DiscountOrderGetDto discount = DiscountDtoConverter.toDiscountOrderGetDto(directDiscountMap.get(String.valueOf(orderItem.getProdNo())));
            DiscountOrderGetDto availableCoupon = cloneAndGetAvailableDiscount(orderItem, discount);
            orderItem.setDiscount(availableCoupon);
        }
    }

    /**
     * 즉시할인(상품,제휴) 조회
     * Front에서 사용가능한 형태로 변경
     *
     * @param orderCoupon
     * @param discount
     * @return
     */
    private DiscountOrderGetDto cloneAndGetAvailableDiscount(OrderCoupon orderCoupon, DiscountOrderGetDto discount) {
        if (discount == null || !DIRECT_DISCOUNT_TYPES.contains(discount.getDiscountKind())) {
            return null;
        }

        /**
         * 할인 제외 조건
         * 상품금액이 할인금액보다 클경우
         * - 즉시/제휴할인 금액이 상품금액을 같은 경우, 즉시할인 적용 제외(정률은 70% 초과할수 없음) 2018.11.27
         */
        //즉시할인 금액 계산 (상품개별할인가 * 주문수량)
        long sumDiscountPrice = getSumDiscountPrice(orderCoupon, discount);
        if (sumDiscountPrice > 0) {
            /** 사용가능 쿠폰만 가져감 */
            DiscountOrderGetDto coupon = (DiscountOrderGetDto) discount.clone();
            coupon.setSalePriceDiscount(sumDiscountPrice);
            return coupon;
        }

        return null;
    }

    private long getSumDiscountPrice(OrderCoupon orderCoupon, DiscountOrderGetDto discount) {
        return orderCoupon.getCartOption().stream()
            .filter(c -> (StringUtils.isBlank(c.getProdTopt1Title()) && StringUtils.isBlank(c.getSaleStatus()) || !c.isNotSale()) && isAvailableDiscountPrice(discount, c.getOptSalePrice()))
            .mapToLong(c -> getDiscountPrice(discount, c.getOptSalePrice()) * c.getQty())
            .sum();
    }

    private boolean isAvailableDiscountPrice(DiscountOrderGetDto discount, long salePrice) {
        return salePrice > discount.calculateDiscountPrice(salePrice);
    }

    private long getDiscountPrice(DiscountOrderGetDto discount, long salePrice) {
        return discount.calculateDiscountPrice(salePrice);
    }
}
