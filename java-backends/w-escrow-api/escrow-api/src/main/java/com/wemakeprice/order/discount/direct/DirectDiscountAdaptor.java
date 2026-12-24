package com.wemakeprice.order.discount.direct;

import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderCardGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.discount.RemoteCardDiscount;
import com.wemakeprice.order.discount.coupon.DiscountDtoConverter;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class DirectDiscountAdaptor {
    private CouponAdaptor couponAdaptor;
    private BenefitRequestFactory benefitRequestFactory;

    /**
     * 적용가능한 즉시할인 조회 (결제수단 조건 포함)
     *
     * @throws Exception
     */
    public List<DiscountOrderCardGetDto> getAvailableCardDiscount(DirectDiscountRequestForAvailable request) {
        RemoteCardDiscount remoteCardDiscount = couponAdaptor.getCardDiscount(benefitRequestFactory.create(request.getDto()));
        List<DiscountOrderCardGetDto> cardDiscounts = DiscountDtoConverter.toDirectCardDiscountResult(remoteCardDiscount).get();

        // 가능한 정책 필터링
        OrderCouponPaymentPolicy paymentPolicy = request.getOrderCouponPaymentPolicy();
        return cardDiscounts.stream()
                .filter(coupon -> coupon.isApplicable(paymentPolicy))
                .collect(Collectors.toList());
    }
}
