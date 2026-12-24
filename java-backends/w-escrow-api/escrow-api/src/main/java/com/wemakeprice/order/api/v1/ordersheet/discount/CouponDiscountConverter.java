package com.wemakeprice.order.api.v1.ordersheet.discount;


import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderCartGetDto;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.cart.ChargeDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.ApplyType;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.ChargeDiscountResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponTypePolicy;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountType;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Collections.reverseOrder;
import static java.util.Comparator.comparing;

public class CouponDiscountConverter {
    private CouponDiscountConverter() {
    }

    public static List<CouponDiscount> fromCouponOrder(List<CouponOrderGetDto> couponOrderGetDtos) {
        /**
         * 쿠폰 정렬 순서
         * 할인금액 높은 순 > 유효기간 종료일 최근순 > 쿠폰번호 빠른 순
         */
        return couponOrderGetDtos.stream()
                .sorted(comparing(CouponOrderGetDto::getSalePriceDiscount, reverseOrder())
                        .thenComparing(CouponOrderGetDto::getValidTimeToSecond)
                        .thenComparing(CouponOrderGetDto::getCouponNo))
                .map(CouponDiscountConverter::fromCouponOrder)
                .collect(Collectors.toList());
    }

    public static List<CouponDiscount> fromCouponOrderCart(List<CouponOrderCartGetDto> couponOrderCartGetDtos) {
        return couponOrderCartGetDtos.stream()
                .map(CouponDiscountConverter::fromCouponOrderCart)
                .collect(Collectors.toList());
    }

    public static CouponDiscount fromCouponOrder(CouponOrderGetDto couponOrderGetDto) {
        CouponDiscount couponDiscount = CouponDiscount.builder()
                .name(couponOrderGetDto.getCouponNm())
                .discountType(DiscountType.from(couponOrderGetDto.getDiscountType()))
                .discountPrice(couponOrderGetDto.getDiscountPrice())
                .salePriceDiscount(couponOrderGetDto.getSalePriceDiscount())
                .discountRate(couponOrderGetDto.getDiscountRate())
                .discountMax(couponOrderGetDto.getDiscountMax())
                .purchaseMin(couponOrderGetDto.getPurchaseMin())
                .parentMethodCd(couponOrderGetDto.getParentMethodCd())
                .paymentMethod(couponOrderGetDto.getPaymentMethod())
                .paymentMethodNm(couponOrderGetDto.getPaymentMethodNm())
                .build();
        couponDiscount.setIssueNo(couponOrderGetDto.getIssueNo());
        couponDiscount.setCouponNo(couponOrderGetDto.getCouponNo());
        couponDiscount.setCouponPurpose(couponOrderGetDto.getCouponPurpose());
        couponDiscount.setCouponType(CouponTypePolicy.from(couponOrderGetDto.getCouponType()));
        couponDiscount.setApplyType(ApplyType.from(couponOrderGetDto.getApplyType()));
        couponDiscount.setCouponEndDt(couponOrderGetDto.getCouponEndDt());
        couponDiscount.setMobileCouponEndDt(couponOrderGetDto.getMobCouponEndDt());
        couponDiscount.setWpayYn(couponOrderGetDto.getWpayYn());
        return couponDiscount;
    }

    public static CouponDiscount fromCouponOrderCart(CouponOrderCartGetDto couponOrderCartGetDto) {
        CouponDiscount couponDiscount = CouponDiscount.builder()
                .name(couponOrderCartGetDto.getCouponNm())
                .discountType(DiscountType.from(couponOrderCartGetDto.getDiscountType()))
                .discountPrice(couponOrderCartGetDto.getDiscountPrice())
                .discountRate(couponOrderCartGetDto.getDiscountRate())
                .discountMax(couponOrderCartGetDto.getDiscountMax())
                .purchaseMin(couponOrderCartGetDto.getPurchaseMin())
                .parentMethodCd(couponOrderCartGetDto.getParentMethodCd())
                .paymentMethod(couponOrderCartGetDto.getPaymentMethod())
                .paymentMethodNm(couponOrderCartGetDto.getPaymentMethodNm())
                .build();
        couponDiscount.setIssueNo(couponOrderCartGetDto.getIssueNo());
        couponDiscount.setCouponNo(couponOrderCartGetDto.getCouponNo());
        couponDiscount.setCouponPurpose(couponOrderCartGetDto.getCouponPurpose());
        couponDiscount.setCouponType(CouponTypePolicy.from(couponOrderCartGetDto.getCouponType()));
        couponDiscount.setApplyType(ApplyType.from(couponOrderCartGetDto.getApplyType()));
        couponDiscount.setCouponEndDt(couponOrderCartGetDto.getCouponEndDt());
        couponDiscount.setMobileCouponEndDt(couponOrderCartGetDto.getMobCouponEndDt());
        couponDiscount.setWpayYn(couponOrderCartGetDto.getWpayYn());
        couponDiscount.setProdNoList(couponOrderCartGetDto.getProdNoList());
        return couponDiscount;
    }

    public static List<ChargeDiscountResponse> fromChargeDiscount(List<ChargeDiscount> chargeDiscount) {
        if (CollectionUtils.isEmpty(chargeDiscount)) {
            return Collections.emptyList();
        }

        return chargeDiscount.stream()
                .map(c -> {
                    ChargeDiscountResponse response = new ChargeDiscountResponse();
                    response.setCardCode(c.getCardCode());
                    response.setCardName(c.getCardName());
                    response.setDiscount(c.getDiscount());
                    response.setDiscountMax(c.getDiscountMax());
                    response.setDiscountType(c.getDiscountType());
                    response.setPurchaseMin(c.getPurchaseMin());
                    response.setPgKind(c.getPgKind());
                    response.setPgMid(c.getPgMid());
                    return response;
                })
                .collect(Collectors.toList());
    }
}
