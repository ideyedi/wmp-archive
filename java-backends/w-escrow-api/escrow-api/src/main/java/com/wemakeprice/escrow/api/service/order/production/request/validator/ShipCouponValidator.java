package com.wemakeprice.escrow.api.service.order.production.request.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.api.service.order.production.OrderCreateParamSet;
import com.wemakeprice.escrow.api.service.order.production.OrderLogicUtil;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.model.YesNoType;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitValidRequest;
import com.wemakeprice.escrow.support.vertical.benefit.VBenefitAdaptor;
import com.wemakeprice.order.discount.coupon.Coupon;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
@Component
public class ShipCouponValidator implements OrderRequestValidator {

    private final CouponAdaptor couponAdaptor;
    private final VBenefitAdaptor vBenefitAdaptor;
    private final BenefitRequestFactory benefitRequestFactory;
    private final OrderCreateParamSet orderCreateParamSet;

    public void validate(OrderRequest orderRequest) {
        if (CollectionUtils.isEmpty(orderRequest.getShipCoupons())) {
            return;
        }

        for (OrderDiscount shipCoupon : orderRequest.getShipCoupons()) {
            shipCouponValidationCheck(shipCoupon, orderRequest);
        }

        this.expireCheck(orderRequest);
    }

    /**
     * 배송비 쿠폰 가격 검증
     */
    private void shipCouponValidationCheck(OrderDiscount orderDiscount, OrderRequest orderRequest) {

        /* 배송비쿠폰 조회, 할인정보 세팅, 분담 주체별 가격 계산 */
        Coupon shipCoupon = orderRequest.getCouponInfoCheck(orderDiscount);
        orderCreateParamSet.setOrderDiscount(orderDiscount, shipCoupon, "");

        /* 쿠폰/즉시할인 분담 주체별 금액 계산 */
        OrderLogicUtil.couponDiscountRateDivision(orderDiscount.getDiscountPrice(), orderDiscount.getWmpChargeRate()
            , orderDiscount.getSellerChargeRate(), orderDiscount.getCardChargeRate(), orderDiscount);

        Bundle bundle = orderRequest.getTargetBundle(orderDiscount.getShipPolicyNo());
        long shipSalePrice = bundle.getBundlePrice();
        long shipDiscountPrice = shipCoupon.calculateDiscountPrice(bundle.getShipFee());

        // 쿠폰에서 넘어오는 값과 비교하기 위해
        /* 최소 구매금액이 배송정책 상품금액 보다 클 경우 AND 최소 구매금액이 0이 아닐 경우 */
        if (shipCoupon.getPurchaseMin() > shipSalePrice && shipCoupon.getPurchaseMin() != 0) {
            log.info("[ORDER_CREATE_ERROR_5054] - 배송비쿠폰 최소구매금액 확인 [생성:{}, 주문서:{}]", shipCoupon.getPurchaseMin(), shipSalePrice);
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5054, EscrowApiResult.ORDER_CREATE_ERROR_5054.getMessage());
        }

        /* 배송비 할인금액이 다를 경우 */
        if (shipDiscountPrice != orderDiscount.getDiscountPrice()) {
            log.info("[ORDER_CREATE_ERROR_5056] - 배송비쿠폰할인금액이 다름 [생성:{}, 주문서:{}]", shipDiscountPrice, orderDiscount.getDiscountPrice());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5056, EscrowApiResult.ORDER_CREATE_ERROR_5056.getMessage());
        }
    }

    /**
     * 배송비쿠폰 유효성 체크 (만료 및 사용가능여부)
     **/
    private void expireCheck(OrderRequest orderRequest) {
        RemoteBenefitValidRequest benefitValidRequest = benefitRequestFactory.createValidRequest(orderRequest, OrderDiscountType.SHIP_COUPON);
        Map<Long, String> rtnCouponMap;
        if (orderRequest.isWStyleApp()) {
            rtnCouponMap = vBenefitAdaptor.validateShipCoupon(benefitValidRequest);
        } else {
            rtnCouponMap = couponAdaptor.validateShipCoupon(benefitValidRequest);
        }

        // 각 상품별 검증이 아닌 전체 한 건 검증으로 변경(2017.09.08)
        String rtnIsCoupon = rtnCouponMap.get(0L);
        if (!YesNoType.isYes(rtnIsCoupon)) {
            log.info("[NOT_COUPON_USE] - 상품쿠폰 유효성 검증 [검증값:{}]", rtnIsCoupon);
            throw new InvalidRequestParameterException(EscrowApiResult.NOT_COUPON_USE, EscrowApiResult.NOT_COUPON_USE.getMessage());
        }
    }
}
