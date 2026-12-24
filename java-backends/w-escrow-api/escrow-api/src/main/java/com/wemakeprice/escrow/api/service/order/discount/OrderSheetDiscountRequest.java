package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponParam;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderSheetDiscountRequest implements OrderDiscountRequest {

    private OrderCouponParam orderCouponParam;
    private List<OrderCoupon> items;
    private OrderCouponPaymentPolicy orderCouponPaymentPolicy;

    public static OrderSheetDiscountRequest empty(OrderCouponParam param) {
        return new OrderSheetDiscountRequest(param, Collections.emptyList(), null);
    }

    public static OrderSheetDiscountRequest create(OrderCouponParam orderCouponParam, List<OrderCoupon> items, OrderCouponPaymentPolicy orderCouponPaymentPolicy) {
        return new OrderSheetDiscountRequest(orderCouponParam, items, orderCouponPaymentPolicy);
    }

    /**
     * 쿠폰,즉시할인 조호를 위한 Param Setting
     */
    @Override
    public BenefitForOrderSetDto getBenefitForOrderSetDto() {
        List<BenefitForOrderByProdSetDto> benefitList = items.stream().map(BenefitForOrderByProdSetDto::create).collect(Collectors.toList());
        BenefitForOrderSetDto benefitForOrderSetDto = new BenefitForOrderSetDto();
        benefitForOrderSetDto.setMid(orderCouponParam.getMid());
        benefitForOrderSetDto.setBenefitForOrderByProdSetDtoList(benefitList);
        benefitForOrderSetDto.setChannelId(orderCouponParam.getAffiliateCd());
        benefitForOrderSetDto.setAgentType(orderCouponParam.getUserAgentType());
        return benefitForOrderSetDto;
    }
}
