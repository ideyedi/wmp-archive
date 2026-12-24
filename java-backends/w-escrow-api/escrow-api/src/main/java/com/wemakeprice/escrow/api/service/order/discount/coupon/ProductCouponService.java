package com.wemakeprice.escrow.api.service.order.discount.coupon;

import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.api.service.order.discount.OrderSheetDiscountRequest;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteCoupon;
import com.wemakeprice.order.discount.coupon.CouponDtoConverter;
import com.wemakeprice.order.product.ProductType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductCouponService {

    private final CouponAdaptor couponAdaptor;
    private final AvailableProductCouponService availableProductCouponService;
    private final BenefitRequestFactory benefitRequestFactory;

    public void injectCoupons(OrderSheetDiscountRequest request) throws Exception {
        if (emptyOrContainsLocalProduct(request.getItems())) {
            return;
        }

        Map<String, List<RemoteCoupon>> couponListMap = couponAdaptor.getProdCoupon(benefitRequestFactory.create(request));
        if (CollectionUtils.isEmpty(couponListMap)) {
            return;
        }

        //쿠폰정보를 화면에서 사용가능하게 유형별로 분류한다. 상품쿠폰(기본,추가), 배송비쿠폰
        for (OrderCoupon item : request.getItems()) {
            List<RemoteCoupon> coupons = couponListMap.get(Long.toString(item.getProdNo()));
            List<CouponOrderGetDto> couponOrderGetDtoList = coupons.stream()
                .map(CouponDtoConverter::toCouponOrderGetDto)
                .collect(Collectors.toList());

            AvailableProductCoupon availableProductCoupon = availableProductCouponService.getAvailable(item, couponOrderGetDtoList, request.getOrderCouponPaymentPolicy());

            item.setCouponProdBasicList(availableProductCoupon.getCouponProdBasicList());
            item.setCouponProdAddList(availableProductCoupon.getCouponProdAddList());
            item.setCouponShipList(availableProductCoupon.getCouponShipList());
        }

        log.info("[injectCoupons] request.getItems() [{}]", request.getItems());
    }

    // 지역상품 포함여부
    private boolean emptyOrContainsLocalProduct(List<OrderCoupon> orderProdCouponList) {
        if (CollectionUtils.isEmpty(orderProdCouponList)) {
            return true;
        }
        return orderProdCouponList.stream()
            .anyMatch(p -> p.getProductType() == ProductType.LOCAL);
    }
}
