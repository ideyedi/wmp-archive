package com.wemakeprice.escrow.api.service.order.discount.auto;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.green.web.client.header.UserAgentType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 주문서 내 결제수단 선택시 할인혜택 툴팁 노출을 위한 결제수단 고정 쿠폰 정보 조회
 * 카드쿠폰 혜택 안내 :
 * 1) PC - 상품쿠폰만, 위메프페이 전용 쿠폰, 간편결제 쿠폰 제외
 * 2) Mobile - 결제수단 고정 쿠폰 모두, 위메프페이 전용 쿠폰 포함, 간편결제 제외 => 해당 로직 사용 안함. 화면 스크립트로 찾아 씀
 */
@Component
public class FixedPaymentCouponFinder {

    public List<String> findFixedPaymentMethodCd(List<OrderCoupon> orderCoupons, UserAgentType userAgentType) {
        List<CouponOrderGetDto> findList = findFixedPaymentCoupon(orderCoupons, userAgentType);
        return findList.stream().map(CouponOrderGetDto::getPaymentMethod).distinct().collect(Collectors.toList());
    }

    /**
     * 결제수단 고정 할인 목록 조회
     */
    public List<CouponOrderGetDto> findFixedPaymentCoupon(List<OrderCoupon> orderCoupons, UserAgentType userAgentType) {
        List<CouponOrderGetDto> findList = Lists.newArrayList();
        for (OrderCoupon orderCoupon : orderCoupons) {
            findList.addAll(fixedPaymentMethodList(orderCoupon.getCouponProdBasicList(), userAgentType));
            findList.addAll(fixedPaymentMethodList(orderCoupon.getCouponProdAddList(), userAgentType));
            if (userAgentType != UserAgentType.PC) {
                findList.addAll(fixedPaymentMethodList(orderCoupon.getCouponShipList(), userAgentType));
            }
        }
        return findList;
    }

    private List<CouponOrderGetDto> fixedPaymentMethodList(List<CouponOrderGetDto> couponOrderGetDtoList, UserAgentType userAgentType) {
        return couponOrderGetDtoList.stream()
                .filter(c -> fixedPaymentCouponForPc(c, userAgentType))
                .collect(Collectors.toList());
    }

    /**
     * PC : 결제수단 고정 할인 노티 대상 여부 (상품 쿠폰에 대해서만)
     * 대상 채널만 & 위메프페이 전용 쿠폰 제외
     */
    private boolean fixedPaymentCouponForPc(CouponOrderGetDto couponOrderGetDto, UserAgentType userAgentType) {
        return StringUtils.isNotBlank(couponOrderGetDto.getParentMethodCd()) && couponOrderGetDto.isApply(userAgentType) && !"Y".equals(couponOrderGetDto.getWpayYn());
    }
}
