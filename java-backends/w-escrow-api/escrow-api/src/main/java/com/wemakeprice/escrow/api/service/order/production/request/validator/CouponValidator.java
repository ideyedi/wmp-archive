package com.wemakeprice.escrow.api.service.order.production.request.validator;

import static com.wemakeprice.escrow.common.Constants.COUPON_APPLY_TYPE_BASIC;
import static com.wemakeprice.escrow.common.Constants.COUPON_DISCOUNT_PROVIDER_PARTNER;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
@Component
public class CouponValidator {

    private final ChargeDiscountValidator chargeDiscountValidator;
    private final CommonCouponValidator commonCouponValidator;
    private final ProductCouponValidator productCouponValidator;
    private final ShipCouponValidator shipCouponValidator;
    private final DiscountCouponValidator discountCouponValidator;

    /**
     * 쿠폰팝업 유효성 체크
     * 즉시할인(상품/제휴), 상품쿠폰(기본/추가), 배송비쿠폰
     * NOTE 쿠폰 결제수단 검증을 위해 간편결제수단 추가 시 EasyPaymentMethodCd enum class 에 결제수단 코드 추가 필요
     */
    public void validationCouponDiscount(OrderRequest orderRequest) {

        // 청구할인
        chargeDiscountValidator.validate(orderRequest);

        if (CollectionUtils.isEmpty(orderRequest.getOrderDiscount())) {
            return;
        }

        /* 상품쿠폰, 배송비쿠폰, 즉시할인별로 유효성 검증을 분리하여 진행 */
        /*
         * 상품쿠폰(기본/추가), 즉시할인(상품/제휴), 배송비쿠폰에 대하여 쿠폰/즉시할인 Service를 호출하여
         * 1. 유효성 검사를 진행 (유효기간 만료, 사용가능여부 등)
         * 2. 쿠폰/즉시할인 정보를 DB에서 조회하여 할인가격을 검증
         * 3. DB에서 조회한 쿠폰/즉시할인 정보를 orderDiscountList 객체에 추가로 저장한다.
         */
        commonCouponValidator.validate(orderRequest);
        productCouponValidator.validate(orderRequest);
        shipCouponValidator.validate(orderRequest);
        discountCouponValidator.validate(orderRequest);

        /* API 조회 결과로 배타체크 & 마이너스 금액 체크 */
        this.orderDiscountExclusiveCheck(orderRequest);

        long totProdCouponPrice = orderRequest.getTotalProductCouponPrice();
        long totShipCouponPrice = orderRequest.getTotalShipCouponPrice();
        long totAffliDiscountPrice = orderRequest.getDiscountPrice();

        // 가격검증을 위해서 SUM 값을 저장한다.
        log.info("[ORDER_VALIDATION_LOGIC] 할인금액 [상품쿠폰:{}, 즉시할인:{}, 배송비쿠폰:{}]", totProdCouponPrice, totAffliDiscountPrice, totShipCouponPrice);

        orderRequest.getTotalOrderPrice().setTotProdCouponPrice(totProdCouponPrice + totAffliDiscountPrice);
        orderRequest.getTotalOrderPrice().setTotShipCouponPrice(totShipCouponPrice);
        orderRequest.getTotalOrderPrice().setTotAffliDiscountPrice(totAffliDiscountPrice);
    }

    /**
     * 즉시할인 / 상품쿠폰 사용시 배타적 관계에 대한 체크
     * 1. 어드민주체 상품즉시할인 / 제휴즉시할인을 사용하게 되면 상품(기본,추가) 쿠폰을 사용 못함.
     * 2. 파트너주체 상품즉시할인을 사용하게 되면 상품(기본)쿠폰을 사용 못함 - 추가쿠폰만 동시 사용 가능
     * 3. 화면단의 이상 혹은 조작으로 인해 상품금액을 넘는 할인이 적용된 경우 Check
     */
    private void orderDiscountExclusiveCheck(OrderRequest orderRequest) {
        Map<Long, List<OrderDiscount>> orderDiscountMap = orderRequest.getOrderDiscount().stream()
                .filter(od -> OrderDiscountType.Target.PRODUCT == od.getOrderDiscountType().getTarget())
                .collect(Collectors.groupingBy(OrderDiscount::getProdNo, Collectors.toList()));

        for (Map.Entry<Long, List<OrderDiscount>> discountEntry : orderDiscountMap.entrySet()) {
            validateByProductGroup(orderRequest, discountEntry);
        }
    }

    private void validateByProductGroup(OrderRequest orderRequest, Map.Entry<Long, List<OrderDiscount>> discountEntry) {
        boolean hasDirectDiscount = false;          // 즉시할인(상품,제휴) 존재여부
        boolean hasPartnerDirectDiscount = false;   // 진행주체 PARTNER 즉시할인 존재여부
        boolean hasProdCoupon = false;              // 상품쿠폰 (기본,추가) 존재여부
        boolean hasProdBasicCoupon = false;         // 상품기본쿠폰 존재여부
        long totDiscountAmtForProd = 0;

        /* 상품에 해당되는 할인(즉시할인,쿠폰) 배타관계 flag 세팅 & 상품에 적용된 할인 금액 합산 */
        List<OrderDiscount> checkDiscountList = discountEntry.getValue();
        for (OrderDiscount discountForProd : checkDiscountList) {
            // 상품별 마이너스(상품가<할인가) 금액 validation 을 위해 합산
            totDiscountAmtForProd += discountForProd.getDiscountPrice();

            // 배타 체크를 위한 flag setting
            OrderDiscountType orderDiscountType = OrderDiscountType.findByCode(discountForProd.getDiscountKind());
            if (orderDiscountType != null) {
                switch (orderDiscountType) {
                    case PROD_DISCOUNT:
                        hasDirectDiscount = true;
                        if (COUPON_DISCOUNT_PROVIDER_PARTNER.equals(discountForProd.getProvider())) {
                            hasPartnerDirectDiscount = true;
                        }
                        break;

                    case AFFI_DISCOUNT:
                        hasDirectDiscount = true;
                        break;

                    case PROD_COUPON:
                        hasProdCoupon = true;
                        if (COUPON_APPLY_TYPE_BASIC.equals(discountForProd.getApplyType())) {
                            hasProdBasicCoupon = true;
                        }
                        break;

                    default: break;
                }
            }
        }

        /* flag 로 배타관계 체크 */
        if (hasDirectDiscount) {
            if (hasPartnerDirectDiscount) {  // 진행주체 PARTNER 즉시할인 있을 경우 - 상품기본쿠폰만 체크
                // 상품 추가쿠폰은 통과
                if (hasProdBasicCoupon) {
                    log.info("[ORDER_CREATE_ERROR_5208] 즉시할인_상품쿠폰_배타체크 - 진행주체 PARTNER 즉시할인<>상품기본쿠폰 동시사용 [prodNo:{}]", discountEntry.getKey());
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5208);
                }
            } else {  // 진행주체 어드민인 즉시할인, 제휴즉시할인 - 상품쿠폰(기본,추가) 모두 사용 불가
                // 어떠한 상품쿠폰이든 가지고 있을 경우 불가
                if (hasProdCoupon) {
                    log.info("[ORDER_CREATE_ERROR_5208] 즉시할인_상품쿠폰_배타체크 - 즉시할인<>상품쿠폰 배타체크 [prodNo:{}]", discountEntry.getKey());
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5208);
                }
            }
        }

        /* 모든 할인금액(상품기본,상품추가,즉시할인) > 상품가 --> 마이너스 금액 발생 */
        long targetProdNo = discountEntry.getKey();
        long orderPrice = orderRequest.getTargetOrderProd(targetProdNo).getOrderPrice();
        if (totDiscountAmtForProd > orderPrice) {
            log.info("[ORDER_CREATE_ERROR_5231] 마이너스금액발생 (할인금액 > 상품금액) - [prodNo:{}, totDiscountAmtForProd:{}, orderPrice(salePrice*qty):{}]",
                    targetProdNo, totDiscountAmtForProd, orderPrice);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5231);
        }
    }
}
