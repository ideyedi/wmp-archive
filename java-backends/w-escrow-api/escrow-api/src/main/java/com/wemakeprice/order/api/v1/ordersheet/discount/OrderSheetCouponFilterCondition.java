package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.ParentMethodCd;
import com.wemakeprice.order.adaptor.v1.ordersheet.wpay.WPayCouponPaymentMethodCd;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public enum OrderSheetCouponFilterCondition {
    IS_NOT_WPAY_COUPON(OrderSheetCouponFilterCondition::isNotWPayCoupon, "위메프페이 쿠폰 재외"),
    COUPON_CAN_BE_PAID_IN_WPAY(OrderSheetCouponFilterCondition::canPaymentWPayCoupon, "위메프페이에서 결제가능한 쿠폰만"),
    BUNDLE_EXCEPT_ENABLED_COUPON(OrderSheetCouponFilterCondition::bundleExceptEnabledCoupon, "장바구니 상품의 파트너사가 2개 이상인 경우에 결제가능한 쿠폰만");

    @Getter
    private final Predicate<CouponDiscount> filter;
    private final String description;

    /**
     * 위메프페이 쿠폰
     */
    public static boolean isWPayCoupon(CouponDiscount couponDiscount) {
        return "Y".equals(couponDiscount.getWpayYn()) ||
                (ParentMethodCd.EASY.getName().equals(couponDiscount.getParentMethodCd()) &&
                    EasyPaymentMethodCd.isWonderPay(couponDiscount.getPaymentMethod()));
    }

    /**
     * 위메프페이 쿠폰 제외
     */
    public static boolean isNotWPayCoupon(CouponDiscount couponDiscount) {
        return !isWPayCoupon(couponDiscount);
    }

    /**
     * 위메프페이 결제가 가능한 쿠폰
     */
    public static boolean canPaymentWPayCoupon(CouponDiscount couponDiscount) {
        return isWPayCoupon(couponDiscount) ||
                ParentMethodCd.CARD.getName().equals(couponDiscount.getParentMethodCd()) ||
                StringUtils.isEmpty(couponDiscount.getParentMethodCd());
    }

    /**
     * 위메프페이에서 장바구니 상품의 파트너사가 2개 이상인 경우에 결제가능한 쿠폰
     */
    public static boolean bundleExceptEnabledCoupon(CouponDiscount couponDiscount) {
        return WPayCouponPaymentMethodCd.isBundleExceptEnable(couponDiscount.getParentMethodCd(), couponDiscount.getPaymentMethod());
    }

    /**
     * 필터 목록으로 변환
     * @param filterStringList
     * @return
     */
    public static List<OrderSheetCouponFilterCondition> convert(List<String> filterStringList){
        if (CollectionUtils.isEmpty(filterStringList)) {
            return Collections.emptyList();
        }

        return filterStringList.stream()
                .filter(StringUtils::isNotEmpty)
                .map( f -> {
                    try {
                        return OrderSheetCouponFilterCondition.valueOf(f);
                    } catch (Exception e) {
                        log.warn("CouponFilter convert Error! value : {}, errorMessage : {}", f, e.getMessage());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 필터 목록을 OR 조건으로 합친다.
     * @param filterStringList
     * @return
     */
    public static Predicate<CouponDiscount> OR(List<String> filterStringList){
        if (CollectionUtils.isEmpty(filterStringList)) {
            return null;
        }

        List<OrderSheetCouponFilterCondition> filters = convert(filterStringList);

        return filters.stream()
                .map(OrderSheetCouponFilterCondition::getFilter)
                .reduce(Predicate::or)
                .orElse(null);
    }
}
