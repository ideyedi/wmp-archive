package com.wemakeprice.escrow.common.dto.order.coupon;

import com.google.common.collect.Maps;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.stream.Collectors.toList;

public class CouponDuplicateFilter {
    private CouponDuplicateFilter() {
    }

    /**
     * 순서 필요없음
     *
     * @param orderProdCouponList
     * @return
     */
    public static List<CouponOrderGetDto> getFilteredOrderCoupons(List<OrderCoupon> orderProdCouponList) {
        //상품 기본쿠폰 중복제거 추출
        List<CouponOrderGetDto> orderCouponOriginInfo = orderProdCouponList.stream()
                .filter(p -> p.getCouponProdBasicList() != null)
                .flatMap(p -> p.getCouponProdBasicList().stream())
                .filter(distinctByKey(CouponOrderGetDto::getCouponNo))
                .collect(toList());

        //상품 추가쿠폰 중복제거 추출
        List<CouponOrderGetDto> orderCouponOriginProdAddInfo = orderProdCouponList.stream()
                .filter(p -> p.getCouponProdAddList() != null)
                .flatMap(p -> p.getCouponProdAddList().stream())
                .filter(distinctByKey(CouponOrderGetDto::getCouponNo))
                .collect(toList());

        //배송비 쿠폰 중복제거 추출
        List<CouponOrderGetDto> orderCouponOriginShipInfo = orderProdCouponList.stream()
                .filter(p -> p.getCouponShipList() != null)
                .flatMap(p -> p.getCouponShipList().stream())
                .filter(distinctByKey(CouponOrderGetDto::getCouponNo))
                .collect(toList());

        orderCouponOriginInfo.addAll(orderCouponOriginProdAddInfo);
        orderCouponOriginInfo.addAll(orderCouponOriginShipInfo);
        return orderCouponOriginInfo;
    }


    public static List<DiscountOrderGetDto> getFilteredDirectDiscountCoupons(List<OrderCoupon> orderProdCouponList) {
        //즉시할인 중복정보 제거
        return orderProdCouponList.stream()
                .filter(p -> p.getDirectProdList() != null)
                .flatMap(p -> p.getDirectProdList().stream())
                .filter(distinctByKey(DiscountOrderGetDto::getDiscountNo))
                .collect(toList());
    }

    /**
     * stream객체에서 중복제거용 Key설정
     *
     * @param keyExtractor
     * @param <T>
     * @return
     */
    private static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = Maps.newHashMap();
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }


}
