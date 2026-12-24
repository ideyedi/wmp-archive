package com.wemakeprice.escrow.api.service.order;

import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderCartGetDto;
import com.wemakeprice.escrow.common.dto.order.coupon.CouponDirectDiscountResponse;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponDiscountCheckParam;
import com.wemakeprice.escrow.common.model.YesNoType;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitValidRequest;
import com.wemakeprice.order.discount.coupon.CartCouponService;
import com.wemakeprice.order.discount.coupon.temp.CouponRequestContext;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

/**
 * Created by we on 2017- 2- 14.
 */
@Service("OrderCouponService")
@RequiredArgsConstructor
public class OrderCouponService {

    private final CouponAdaptor couponAdaptor;
    private final CartCouponService cartCouponService;
    private final BenefitRequestFactory benefitRequestFactory;

    /**
     * 장바구니 쿠폰, 카드사즉시할인 조회
     */
    public CouponDirectDiscountResponse selectOrderCartCouponAndCardDiscount(CouponRequestContext couponRequestContext) throws Exception {

        // 장바구니쿠폰 조회
        List<CouponOrderCartGetDto> couponCartOrderGetDtoList = cartCouponService.getCoupons(couponRequestContext);
        // 카드사즉시할인 조회 - 제거
//        List<DiscountOrderCardGetDto> discountOrderCardGetDtoList = cardDirectDiscountService.getDiscounts(couponRequestContext);

        CouponDirectDiscountResponse couponDirectDiscountResponse = new CouponDirectDiscountResponse();
        couponDirectDiscountResponse.setCouponCartOrderGetDtoList(couponCartOrderGetDtoList);
        couponDirectDiscountResponse.setDiscountOrderCardGetDtoList(Collections.emptyList());

        return couponDirectDiscountResponse;
    }

    /**
     * 쿠폰팝업 유효성 검사
     */
    public String orderCouponPopupCheck(OrderCouponDiscountCheckParam orderCouponDiscountCheckParam) {
        YesNoType couponPopupCheck = YesNoType.YES;

        // 상품쿠폰 유효성 체크
        if (!ObjectUtils.isEmpty(orderCouponDiscountCheckParam.getProdCouponCheck())) {
            RemoteBenefitValidRequest benefitValidRequest = benefitRequestFactory.createValidRequest(orderCouponDiscountCheckParam, OrderDiscountType.PROD_COUPON);
            Map<Long, String> rtnCouponMap = couponAdaptor.validateProdCoupon(benefitValidRequest);

            //각 상품별 검증이 아닌 전체한건 검증으로 변경(2017.09.08)
            couponPopupCheck = checkCouponValidYn(rtnCouponMap);
        }


        // 배송비쿠폰 유효성 체크
        if (!ObjectUtils.isEmpty(orderCouponDiscountCheckParam.getShipCouponCheck()) && YesNoType.YES.equals(couponPopupCheck)) {
            RemoteBenefitValidRequest benefitValidRequest = benefitRequestFactory.createValidRequest(orderCouponDiscountCheckParam, OrderDiscountType.SHIP_COUPON);
            Map<Long, String> rtnCouponMap = couponAdaptor.validateShipCoupon(benefitValidRequest);

            //각 상품별 검증이 아닌 전체한건 검증으로 변경(2017.09.08)
            couponPopupCheck = checkCouponValidYn(rtnCouponMap);
        }

        // 상품쿠폰/즉시할인 유효성 체크
        if (!ObjectUtils.isEmpty(orderCouponDiscountCheckParam.getDiscountCheck()) && YesNoType.YES.equals(couponPopupCheck)) {
            RemoteBenefitValidRequest benefitValidRequest = benefitRequestFactory.createValidRequest(orderCouponDiscountCheckParam, OrderDiscountType.AFFI_DISCOUNT);
            Map<Integer, String> rtnDiscountMap = couponAdaptor.validProdDiscount(benefitValidRequest);

            //각 상품별 검증이 아닌 전체한건 검증으로 변경(2017.09.11)
            couponPopupCheck = checkDiscountValidYn(rtnDiscountMap);
        }

        // 장바구니 쿠폰
        if (!ObjectUtils.isEmpty(orderCouponDiscountCheckParam.getCartCouponCheck()) && YesNoType.YES.equals(couponPopupCheck)) {
            RemoteBenefitValidRequest benefitValidRequest = benefitRequestFactory.createValidRequest(orderCouponDiscountCheckParam, OrderDiscountType.CART_COUPON);
            Map<Long, String> rtnCouponMap = couponAdaptor.validateCartCoupon(benefitValidRequest);

            //각 상품별 검증이 아닌 전체한건 검증으로 변경(2017.09.11)
            couponPopupCheck = checkCouponValidYn(rtnCouponMap);
        }

        return couponPopupCheck.stringValue();
    }

    /**
     * 장바구니쿠폰 유효성 검사
     */
    public String orderCouponCartCheck(OrderCouponDiscountCheckParam orderCouponDiscountCheckParam) {
        YesNoType couponPopupCheck = YesNoType.YES;

        if (!orderCouponDiscountCheckParam.getCartCouponCheck().isEmpty()) {
            RemoteBenefitValidRequest benefitValidRequest = benefitRequestFactory.createValidRequest(orderCouponDiscountCheckParam, OrderDiscountType.CART_COUPON);
            Map<Long, String> rtnCouponMap = couponAdaptor.validateCartCoupon(benefitValidRequest);

            //각 상품별 검증이 아닌 전체한건 검증으로 변경(2017.09.11)
            couponPopupCheck = checkCouponValidYn(rtnCouponMap);
        }

        if (!orderCouponDiscountCheckParam.getCardDiscountCheck().isEmpty()) {
            RemoteBenefitValidRequest benefitValidRequest = benefitRequestFactory.createValidRequest(orderCouponDiscountCheckParam, OrderDiscountType.CARD_DISCOUNT);
            Map<Integer, Object> rtnDiscountMap = couponAdaptor.validCardDiscount(benefitValidRequest);

            // 각 상품별 검증이 아닌 전체한건 검증으로 변경(2017.09.11)
            if (CollectionUtils.isEmpty(rtnDiscountMap)) {
                couponPopupCheck = YesNoType.NO;
            } else {
                Map<?, ?> rtnIsDiscount = (Map<?, ?>) rtnDiscountMap.get(0);
                if (ObjectUtils.isEmpty(rtnIsDiscount) || ObjectUtils.isEmpty(rtnIsDiscount.get("isUse")) || YesNoType.isNo((String) rtnIsDiscount.get("isUse"))) {
                    couponPopupCheck = YesNoType.NO;
                }
            }
        }

        return couponPopupCheck.stringValue();
    }


    /**
     * couponService에서 받아온 couponMap으로 쿠폰 유효성 체크
     * 비어있거나 N인 경우 유효하지 않은 쿠폰
     * key:Long
     */
    private YesNoType checkCouponValidYn(Map<Long, String> couponMap) {
        if (CollectionUtils.isEmpty(couponMap)) {
            return YesNoType.NO;
        }

        String rtnIsCoupon = couponMap.get(0L);
        return YesNoType.isNoOrNone(rtnIsCoupon) ? YesNoType.NO : YesNoType.YES;
    }

    /**
     * discountService에서 받아온 discountMap으로 쿠폰 유효성 체크
     * 비어있거나 N인 경우 유효하지 않은 쿠폰
     * key:Integer
     */
    private YesNoType checkDiscountValidYn(Map<Integer, String> discountMap) {
        if (CollectionUtils.isEmpty(discountMap)) {
            return YesNoType.NO;
        }

        String rtnIsDiscount = discountMap.get(0);
        return YesNoType.isNoOrNone(rtnIsDiscount) ? YesNoType.NO : YesNoType.YES;
    }
}
