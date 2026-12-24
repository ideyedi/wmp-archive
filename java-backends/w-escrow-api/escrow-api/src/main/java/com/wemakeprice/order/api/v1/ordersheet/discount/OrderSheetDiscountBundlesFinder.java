package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.escrow.api.service.order.discount.OrderSheetDiscountFinder;
import com.wemakeprice.escrow.api.service.order.discount.OrderSheetDiscountRequest;
import com.wemakeprice.escrow.api.service.order.discount.OrderSheetDiscountRequestFactory;
import com.wemakeprice.escrow.api.service.order.discount.auto.AutoDiscountApplier;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponParam;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
public class OrderSheetDiscountBundlesFinder {

    private final OrderSheetDiscountRequestFactory orderSheetDiscountRequestFactory;
    private final OrderSheetDiscountFinder orderSheetDiscountFinder;
    private final AutoDiscountApplier autoDiscountApplier;
    private final OrderSheetDiscountBundlesFilter orderSheetDiscountBundlesFilter;

    /**
     * 즉시,배송,상품 할인
     *
     * @param request
     * @return
     * @throws Exception
     */
    public List<DiscountBundle> find(DiscountRequest request, Predicate<CouponDiscount> filter) throws Exception {
        
        //할인 정보 조회 및 셋팅
        OrderCouponParam orderCouponParam = OrderCouponParam.create(request.getMid(), request.getCartPathNo(), request.getAffiliateCd(), request.getUserAgentType());
        OrderSheetDiscountRequest orderSheetDiscountRequest = orderSheetDiscountRequestFactory.create(orderCouponParam);
        OrderCouponBundle orderCouponBundle = orderSheetDiscountFinder.get(orderSheetDiscountRequest);

        List<DiscountBundle> discountBundles = DiscountBundleConverter.from(orderCouponBundle);
        if (request.isAutoDiscountApply()) {
            autoDiscountApplier.applyAutoDiscountsToBundles(discountBundles, orderCouponBundle);
        }
        return orderSheetDiscountBundlesFilter.filter(discountBundles, filter);
    }
}
