package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CartDiscountRequestFactory {

    public CartDiscountRequest create(List<Cart> carts, long mid, Long affiliateCd) {

        List<OrderCoupon> items = createItems(carts);
        BenefitForOrderSetDto benefitForOrderSetDto = createBenefitForOrderSetDto(items, mid, affiliateCd);
        return CartDiscountRequest.create(items, benefitForOrderSetDto);
    }

    private BenefitForOrderSetDto createBenefitForOrderSetDto(List<OrderCoupon> items, long mid, Long affiliateCd) {
        List<BenefitForOrderByProdSetDto> benefitForOrderByProdSetDtoList = convertBenefitForOrderByProdSetDto(items);
        BenefitForOrderSetDto benefitForOrderSetDto = new BenefitForOrderSetDto();
        benefitForOrderSetDto.setMid(mid);
        benefitForOrderSetDto.setBenefitForOrderByProdSetDtoList(benefitForOrderByProdSetDtoList);
        benefitForOrderSetDto.setChannelId(affiliateCd);
        return benefitForOrderSetDto;
    }

    private List<OrderCoupon> createItems(List<Cart> carts) {
        return convertOrderItem(carts);
    }

    private List<OrderCoupon> convertOrderItem(List<Cart> carts) {
        return carts.stream()
                .map(OrderCouponConverter::toOrderCoupon)
                .collect(Collectors.toList());
    }

    private List<BenefitForOrderByProdSetDto> convertBenefitForOrderByProdSetDto(List<OrderCoupon> carts) {
        return carts.stream()
                .map(BenefitForOrderByProdSetDto::create)
                .collect(Collectors.toList());
    }
}
