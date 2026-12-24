package com.wemakeprice.escrow.api.service.order.production.request.validator;

import static com.wemakeprice.escrow.common.Constants.COUPON_DISCOUNT_PROVIDER_PARTNER;
import static com.wemakeprice.escrow.common.Constants.DISCOUNT;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.api.service.order.production.OrderDiscountLogic;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountInfoCheckForOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.realtime.wmp.WmpPartnerPrice;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.model.YesNoType;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitValidRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
@Component
public class DiscountCouponValidator implements OrderRequestValidator {

    private final OrderDiscountLogic orderDiscountLogic;
    private final CouponAdaptor couponAdaptor;
    private final BenefitRequestFactory benefitRequestFactory;

    public void validate(OrderRequest orderRequest) {
        if (CollectionUtils.isEmpty(orderRequest.getDiscountCoupons())) {
            return;
        }

        for (OrderDiscount discountCoupon : orderRequest.getDiscountCoupons()) {
            discountCouponValidationCheck(discountCoupon, orderRequest);
        }

        /* 즉시할인(상품/제휴) 유효성 체크 */
        expireCheck(orderRequest);
    }

    /**
     * 상품/제휴 즉시할인 정보를 서버에서 조회한 후 주문서에서 요청된 정보와 비교한다.
     * 1. 할인금액 > 상품금액 : 즉시할인 정보 이상
     * 2. 주문서즉시할인금액 != 서버 즉시할인금액 : 즉시할인 정보 이상
     */
    private void discountCouponValidationCheck(OrderDiscount affiDiscount, OrderRequest orderRequest) {
        /* 상품/제휴 즉시할인 조회, 할인정보세팅, 분담주체별 가격 계산 */
        Map<String, Object> discountMap = orderDiscountLogic.couponSetting(affiDiscount, DISCOUNT);
        DiscountInfoCheckForOrderGetDto discount = (DiscountInfoCheckForOrderGetDto) discountMap.get(DISCOUNT);
        long sumDiscountPrice = getDiscountPrice(orderRequest, affiDiscount, discount);

        Prod resultProd = orderRequest.getProduct(affiDiscount.getProdNo());
        Etc etc = resultProd.getEtc();
        affiDiscount.setIsSupportWmp(getSupportWmp(affiDiscount, etc));

        /* 상품/제휴 즉시할인 금액이 다를경우 */
        if (sumDiscountPrice != affiDiscount.getDiscountPrice()) {
            log.info("[ORDER_CREATE_ERROR_5053] - 즉시할인 금액 [생성:{}, 주문서:{}]", sumDiscountPrice, affiDiscount.getDiscountPrice());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5053);
        }

        /* 제휴할인 채널정보가 서로 다를경우 */
        Long affiliated = orderRequest.getAffiliateCd();
        if (OrderDiscountType.AFFI_DISCOUNT.getCode().equals(affiDiscount.getDiscountKind())) {
            if (affiliated == null || !affiliated.equals(discount.getChannelId())) {
                log.info("[ORDER_CREATE_ERROR_5071] - 제휴채널 정보 [즉시할인:{}, 주문서(쿠키):{}]", discount.getChannelId(), affiliated);
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5071);
            }
        }
    }

    String getSupportWmp(OrderDiscount affiDiscount, Etc etc) {
        /* 위메프 지원할인 프로그램 여부 값 비교 */
        // 즉시할인별 파트너 수수료 부담여부가 Y 이면 지원할인 미대상. N 세팅
        if (affiDiscount.isSupportWmpExcept()) {
            return YesNoType.NO.stringValue();
        }

        // 상품 즉시할인 대상 && 상품 수수료 제외 pool 존재 이거나 지원할인 적용제외이면 지원할인 미대상
        if (etc.isProductDiscountSupport() && affiDiscount.getOrderDiscountType() == OrderDiscountType.PROD_DISCOUNT) {
            return YesNoType.NO.stringValue();
        }

        // 제휴 즉시할인 대상 && 제휴 수수료 제외 pool 에 존재이거나 지원할인 적용제외이면 지원할인 미대상
        if (etc.isAffiDiscountSupport() && affiDiscount.getOrderDiscountType() == OrderDiscountType.AFFI_DISCOUNT) {
            return YesNoType.NO.stringValue();
        }

        return affiDiscount.getIsSupportWmp();
    }

    /**
     * 쿠폰/즉시할인에 대한 유효기간 등을 검증한다.
     */
    void expireCheck(OrderRequest orderRequest) {
        RemoteBenefitValidRequest request = benefitRequestFactory.createValidRequest(orderRequest, OrderDiscountType.PROD_DISCOUNT);
        Map<Integer, String> rtnDiscountMap = couponAdaptor.validProdDiscount(request);

        // 각 상품별 검증이 아닌 전체 한 건 검증으로 변경(2017.09.08)
        String rtnIsDiscount = rtnDiscountMap.get(0);
        if (!YesNoType.isYes(rtnIsDiscount)) {
            log.info("[NOT_COUPON_USE] - 즉시할인 유효성 검증 [검증값:{}]", rtnIsDiscount);
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_COUPON_USE);
        }
    }

    private long getDiscountPrice(OrderRequest orderRequest, OrderDiscount orderDiscount, DiscountInfoCheckForOrderGetDto discount) {
        Prod resultProd = orderRequest.getProduct(orderDiscount.getProdNo());
        OrderProd orderProd = orderRequest.getTargetOrderProd(orderDiscount);

        // 옵션가 금액이 존재하는경우에만 옵션가 계산
        boolean includeOptPrice = orderProd.getOrderOpt().stream()
            .anyMatch(c -> c.getOptPrice() != 0);

        if (includeOptPrice && resultProd.getOption().getSel().isOptUse()) {
            List<Long> discountInfo = new ArrayList<>();
            for (OrderOpt opt : orderProd.getOrderOpt()) {
                long prodPrice = orderProd.getProdPrice() + opt.getOptPrice();
                long discountPrice = discount.calculateDiscountPrice(orderProd.getProdPrice() + opt.getOptPrice());
                if (prodPrice > discountPrice) {
                    discountPriceCheck(discountPrice, prodPrice);
                    discountInfo.add(discountPrice * opt.getOptQty());
                }
            }

            return discountInfo.stream()
                .reduce(0L, Long::sum);
        }

        long discountPrice = discount.calculateDiscountPrice(orderProd.getProdPrice());

        /* 실시간 가격 체크 파트너 주체 할인인 경우 할인번호와 할인가를 세팅 */
        if (COUPON_DISCOUNT_PROVIDER_PARTNER.equals(EscrowStringUtils.NVL(discount.getProvider()))) {
            for (WmpPartnerPrice wmpPartnerPrice : orderRequest.getWmpPartnerPriceList()) {
                if (wmpPartnerPrice.getProductPriceInfo().getProductNo() == orderDiscount.getProdNo()) {
                    wmpPartnerPrice.getProductPriceInfo().setDiscountNo(discount.getDiscountNo());
                    wmpPartnerPrice.getProductPriceInfo().setDiscountPrice(discountPrice);
                }
            }
        }

        discountPriceCheck(discountPrice, orderProd.getProdPrice());
        return discountPrice * orderProd.getProdQty();
    }

    private void discountPriceCheck(long discountPrice, long prodPrice) {
        /* 상품/제휴 즉시할인 금액이 상품금액보다 많거나 같을경우 */
        if (discountPrice >= prodPrice) {
            log.info("[ORDER_CREATE_ERROR_5052] - 즉시할인 상품금액(수량제외) 비교 [할인금액:{}, 상품금액:{}]", discountPrice, prodPrice);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5052);
        }
    }
}
