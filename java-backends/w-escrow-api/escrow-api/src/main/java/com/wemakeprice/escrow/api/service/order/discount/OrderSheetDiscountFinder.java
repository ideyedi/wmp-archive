package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.api.service.order.discount.coupon.ProductCouponService;
import com.wemakeprice.escrow.api.service.order.discount.direct.ProductDirectDiscountService;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
public class OrderSheetDiscountFinder {

    private final ProductCouponService productCouponService;
    private final ProductDirectDiscountService productDirectDiscountService;

    public OrderCouponBundle get(OrderSheetDiscountRequest request) throws Exception {
        if (CollectionUtils.isEmpty(request.getItems())) {
            return OrderCouponBundle.empty();
        }

        //상품쿠폰, 배송비쿠폰 정보 조회
        productCouponService.injectCoupons(request);

        //즉시할인정보를 조회
        productDirectDiscountService.injectCoupons(request);

        return OrderCouponBundle.create(request.getItems());
    }
}
