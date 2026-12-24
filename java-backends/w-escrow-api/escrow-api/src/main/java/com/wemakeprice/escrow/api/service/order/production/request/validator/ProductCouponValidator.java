package com.wemakeprice.escrow.api.service.order.production.request.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.api.service.order.production.OrderCreateParamSet;
import com.wemakeprice.escrow.api.service.order.production.OrderLogicUtil;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.model.YesNoType;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitValidRequest;
import com.wemakeprice.escrow.support.vertical.benefit.VBenefitAdaptor;
import com.wemakeprice.green.web.client.header.WmpAppName;
import com.wemakeprice.order.discount.coupon.Coupon;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
@Component
public class ProductCouponValidator implements OrderRequestValidator {

    private final CouponAdaptor couponAdaptor;
    private final VBenefitAdaptor vBenefitAdaptor;
    private final BenefitRequestFactory benefitRequestFactory;
    private final OrderCreateParamSet orderCreateParamSet;

    public void validate(OrderRequest orderRequest) {
        if (CollectionUtils.isEmpty(orderRequest.getProductCoupons())) {
            return;
        }

        for (OrderDiscount prodCoupon : orderRequest.getProductCoupons()) {
            productCouponValidationCheck(prodCoupon, orderRequest);
        }

        /* 상품쿠폰 유효성 체크 (만료 및 사용가능여부) */
        this.expireCheck(orderRequest);
    }


    /**
     * 쿠폰정보를 서버에서 조회한 후 주문서에서 요청된 정보와 비교한다.
     * 1. 최소 구매금액 > 상품 구매금액 && 최소 구매금액 != 0 : 쿠폰정보 이상
     * 2. 할인금액 > 상품 구매금액 : 쿠폰정보 이상
     * 3. 주문서 할인금액 != 서버 쿠폰정보 할인금액 : 쿠폰정보 이상
     * 4. 특정 카드사 할인인 경우는 결제수단 비교 서로 다를 경우 : 쿠폰정보 이상
     */
    private void productCouponValidationCheck(OrderDiscount orderDiscount, OrderRequest orderRequest) {

        /* 상품 쿠폰정보 조회, 할인 정보 세팅, 분담 주체별 가격 계산 */
        Coupon prodCoupon = orderRequest.getCouponInfoCheck(orderDiscount);
        orderCreateParamSet.setOrderDiscount(orderDiscount, prodCoupon, "");

        /* 쿠폰/즉시할인 분담 주체별 금액 계산 */
        OrderLogicUtil.couponDiscountRateDivision(orderDiscount.getDiscountPrice(), orderDiscount.getWmpChargeRate(),
                orderDiscount.getSellerChargeRate(), orderDiscount.getCardChargeRate(), orderDiscount);

        OrderProd orderProd = orderRequest.getTargetOrderProd(orderDiscount);
        long salePriceSum = orderProd.getOrderPrice();
        long discountPrice = prodCoupon.getDiscountPrice(salePriceSum);

        // 쿠폰에서 넘어오는 값과 비교하기 위해
        Prod resultProd = orderRequest.getProduct(orderDiscount.getProdNo());
        Etc etc = resultProd.getEtc();

        log.info("[ORDER_VALIDATION_LOGIC] 위메프 지원할인 프로그램 여부 [위메프 지원할인 여부:{}, 상품쿠폰수수료부담 여부:{}, 위메프 지원할인 적용제외 여부:{}]",
                orderDiscount.getIsSupportWmp(), etc.getCouponDiscountSupportYn(), orderDiscount.getIsSupportWmpExcept());
        orderDiscount.setIsSupportWmp(getIsSupportWmp(orderDiscount, etc));

        /* 최소 구매금액이 상품금액보다 클 경우 AND 최소 구매금액이 0이 아닐경우 */
        if (prodCoupon.getPurchaseMin() > salePriceSum && prodCoupon.getPurchaseMin() != 0) {
            log.info("[ORDER_CREATE_ERROR_5048] - 상품쿠폰 최소구매금액 조건 미달 [생성:{}, 주문서:{}]", prodCoupon.getPurchaseMin(), salePriceSum);
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5048, EscrowApiResult.ORDER_CREATE_ERROR_5048.getMessage());

        }

        /* 할인금액이 상품 구매금액보다 클 경우 */
        if (discountPrice > salePriceSum) {
            log.info("[ORDER_CREATE_ERROR_5049] - 할인금액이 상품구매금액보다 큼 [생성:{}, 주문서:{}]", discountPrice, salePriceSum);
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5049, EscrowApiResult.ORDER_CREATE_ERROR_5049.getMessage());

        }

        /* 생성에서 계산한 할인금액과 주문서에 할인금액이 다를경우 */
        if (discountPrice != orderDiscount.getDiscountPrice()) {
            log.info("[ORDER_CREATE_ERROR_5050] - 상품쿠폰 할인금액이 다름 [생성:{}, 주문서:{}]", discountPrice, orderDiscount.getDiscountPrice());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5050, EscrowApiResult.ORDER_CREATE_ERROR_5050.getMessage());

        }

        /* 할인쿠폰에 결제수단과 고객이 결제한 결제수단이 다를경우 */
    }

    String getIsSupportWmp(OrderDiscount orderDiscount, Etc etc) {
        // 상품쿠폰 파트너 수수료 분담 여부가 Y 이거나 지원할인 적용제외이면 지원할인 미대상. N 세팅
        if (YesNoType.isYes(etc.getCouponDiscountSupportYn()) || orderDiscount.isSupportWmpExcept()) {
            return YesNoType.NO.stringValue();
        }

        return orderDiscount.getIsSupportWmp();
    }

    /**
     * 상품쿠폰의 유효기간을 검증한다.
     */
    void expireCheck(OrderRequest orderRequest) {
        RemoteBenefitValidRequest benefitValidRequest = benefitRequestFactory.createValidRequest(orderRequest, OrderDiscountType.PROD_COUPON);
        Map<Long, String> rtnCouponMap;
        if (orderRequest.isWStyleApp()) {
            rtnCouponMap = vBenefitAdaptor.validateProdCoupon(benefitValidRequest);
        } else {
            rtnCouponMap = couponAdaptor.validateProdCoupon(benefitValidRequest);
        }

        // 각 상품별 검증이 아닌 전체 한 건 검증으로 변경(2017.09.08)
        String rtnIsCoupon = rtnCouponMap.get(0L);
        if (!YesNoType.isYes(rtnIsCoupon)) {
            log.info("[NOT_COUPON_USE] - 상품쿠폰 유효성 검증 [검증값:{}]", rtnIsCoupon);
            throw new InvalidRequestParameterException(EscrowApiResult.NOT_COUPON_USE, EscrowApiResult.NOT_COUPON_USE.getMessage());
        }
    }
}
