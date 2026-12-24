package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.escrow.api.service.order.OrderCouponService;
import com.wemakeprice.escrow.common.dto.order.coupon.CouponDirectDiscountResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.PurchaseType;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountRequest;
import com.wemakeprice.order.discount.coupon.temp.CouponRequestContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
public class OrderSheetCartDiscountFinder {

    private final OrderCouponService orderCouponService;
    private final OrderSheetCartDiscountFilter cartDiscountFilter;

    /**
     * 장바구니 할인
     * 지역상품 주문시 장바구니쿠폰, 카드사즉시할인 제한
     *
     * @param request
     * @return
     * @throws Exception
     */
    public List<CouponDiscount> find(DiscountRequest request, Predicate<CouponDiscount> filter) throws Exception {
        if (request.getPurchaseType() == PurchaseType.LOCAL) {
            return Collections.emptyList();
        }

        CouponRequestContext couponRequestContext = CouponRequestContext.create(request);
        CouponDirectDiscountResponse couponDirectDiscountResponse = orderCouponService.selectOrderCartCouponAndCardDiscount(couponRequestContext);
        List<CouponDiscount> couponDiscounts = CouponDiscountConverter.fromCouponOrderCart(couponDirectDiscountResponse.getCouponCartOrderGetDtoList());
        return cartDiscountFilter.filter(couponDiscounts, filter);
    }
}
