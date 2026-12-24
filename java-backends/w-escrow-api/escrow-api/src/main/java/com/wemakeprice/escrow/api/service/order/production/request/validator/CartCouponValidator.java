package com.wemakeprice.escrow.api.service.order.production.request.validator;

import static com.wemakeprice.escrow.common.Constants.CART_DISCOUNT_APPLY_PRICE;
import static com.wemakeprice.escrow.common.Constants.NONE;
import static com.wemakeprice.order.LogMarker.ORDER_CREATE_STEP;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.discount.BenefitRequestFactory;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.CardDiscountCheckGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.CardDiscountInfoGetDto;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;
import com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderProd;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.model.Delimiter;
import com.wemakeprice.escrow.common.model.YesNoType;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.order.coupon.OrderDiscountType;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitProd;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitRequest;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitValidRequest;
import com.wemakeprice.escrow.support.vertical.benefit.VBenefitAdaptor;
import com.wemakeprice.green.web.client.header.WmpAppName;
import com.wemakeprice.order.discount.DiscountCalculateRule;
import com.wemakeprice.order.discount.DiscountCalculateType;
import com.wemakeprice.order.discount.coupon.Coupon;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

@Slf4j
@RequiredArgsConstructor
@Component
public class CartCouponValidator {

    private final CouponAdaptor couponAdaptor;
    private final VBenefitAdaptor vBenefitAdaptor;
    private final BenefitRequestFactory benefitRequestFactory;

    /**
     * 장바구니 할인 유효성 체크 (장바구니 쿠폰, 카드사 즉시할인)
     * NOTE. 쿠폰 결제수단 검증을 위해 간편결제수단 추가 시 EasyPaymentMethodCd enum class 에 결제수단 코드 추가 필요
     */
    public void validationCartDiscount(OrderRequest orderRequest) {
        OrderDiscountCart orderDiscountCart = orderRequest.getOrderDiscountCart();
        /* 장바구니 할인 정보가 없으면 Return */
        if (orderDiscountCart == null || NONE.equals(orderDiscountCart.getDiscountKind()) || "".equals(orderDiscountCart.getDiscountKind())) {
            return;
        }

        long totalCartDiscountPrice = 0L;
        boolean isCartDiscountType = false;
        OrderDiscountType orderDiscountType = OrderDiscountType.findByCode(orderDiscountCart.getDiscountKind());
        if (orderDiscountType != null) {
            switch (orderDiscountType) {
                /* 장바구니쿠폰 유효성 */
                case CART_COUPON:
                    totalCartDiscountPrice = this.cartValidationCheck(orderRequest);
                    isCartDiscountType = true;
                    break;

                /* 카드사즉시할인 유효성 */
                case CARD_DISCOUNT:
                    totalCartDiscountPrice = this.cardValidationCheck(orderRequest);
                    isCartDiscountType = true;
                    break;

                default: break;
            }
        }
        /* 장바구니할인 유형이 아닐경우 오류 처리 */
        if (!isCartDiscountType) {
            log.info(ORDER_CREATE_STEP, "- 장바구니 할인 유형 오류 ... 주문서={}", orderDiscountCart.getDiscountKind());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5088);
        }

        orderRequest.getTotalOrderPrice().setTotCartDiscountPrice(totalCartDiscountPrice);
    }

    /**
     * 장바구니쿠폰 유효성 검사 및 가격검증
     */
    private long cartValidationCheck(OrderRequest orderRequest) {

        Map<Long, TotalOrderProd> totalOrderProdMap = orderRequest.getTotalOrderPrice().getTotOrderProdMap();

        /* 유효성검증을위한 ParameterSetting */
        List<RemoteBenefitProd> benefitProds = new ArrayList<>();

        // 할인대상 상품 저장
        long totalSalePrice = 0;
        for (Long eachProdNo : orderRequest.getOrderDiscountCart().getApplyProdNos()) {

            /* 유효성검증을 위한 상품번호, 카테고리번호 Setting */
            Prod resultProd = orderRequest.getProduct(eachProdNo);
            benefitProds.add(BenefitRequestFactory.create(BenefitForOrderByProdSetDto.create(resultProd)));

            // 해당상품 할인금액 추출
            long prodDiscountPrice = orderRequest.getOrderDiscount().stream()
                .filter(p -> !OrderDiscountType.SHIP_COUPON.getCode().equals(p.getDiscountKind()) && Objects.equals(p.getProdNo(), eachProdNo))
                .mapToLong(OrderDiscount::getDiscountPrice)
                .sum();

            // 쿠폰팝업 할인 적용 후 상품금액이 500원 미만일 경우는 할인대상에서 제외
            long orderPrice = totalOrderProdMap.get(eachProdNo).getOrderPrice();
            if ((orderPrice - prodDiscountPrice) >= CART_DISCOUNT_APPLY_PRICE) {
                totalSalePrice += orderPrice - prodDiscountPrice;
            }
        }

        // 장바구니 할인 Validation
        /* 장바구니 쿠폰 DB정보 조회 */
        Coupon cartCoupon = orderRequest.getCoupon(orderRequest.getOrderDiscountCart());
        long cartDiscountPrice = cartCoupon.calculateDiscountPrice(totalSalePrice);

        /* 최소 구매금액이 상품금액보다 클 경우 AND 최소 구매금액이 0이 아닐 경우 */
        if (cartCoupon.getPurchaseMin() > totalSalePrice && cartCoupon.getPurchaseMin() != 0) {
            log.info(ORDER_CREATE_STEP, "- 장바구니쿠폰 검증 오류 최소금액: {}, , 대상상품금액: {}", cartCoupon.getPurchaseMin(), totalSalePrice);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5057);
        }

        /* 할인금액이 상품 구매금액보다 클 경우 */
        if (cartDiscountPrice > totalSalePrice) {
            log.info(ORDER_CREATE_STEP, "- 장바구니쿠폰 금액 검증 오류... 할인금액: {}, 대상상품금액: {}", cartDiscountPrice, totalSalePrice);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5058);
        }

        /* 생성에서 계산한 할인금액과 주문서에 할인금액이 다를 경우 */
        if (cartDiscountPrice != orderRequest.getOrderDiscountCart().getDiscountPrice()) {
            log.info(ORDER_CREATE_STEP, "- 장바구니쿠폰 금액 검증 오류 할인금액: {}, 주문서: {}", cartDiscountPrice, orderRequest.getOrderDiscountCart().getDiscountPrice());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5059);
        }

        List<RemoteBenefitRequest> benefitRequests = new ArrayList<>();
        benefitRequests.add(RemoteBenefitRequest.create(orderRequest.getOrderDiscountCart().getIssueNo(), orderRequest.getOrderDiscountCart().getCouponNo(), benefitProds));

        RemoteBenefitValidRequest benefitValidRequest = benefitRequestFactory.create(orderRequest.getPaymentOrder(), benefitRequests);
        Map<Long, String> rtnCouponMap;
        if (orderRequest.isWStyleApp()) {
            rtnCouponMap = vBenefitAdaptor.validateCartCoupon(benefitValidRequest);
        } else {
            rtnCouponMap = couponAdaptor.validateCartCoupon(benefitValidRequest);
        }

        //각 상품별 검증이 아닌 전체 한 건 검증으로 변경(2017.09.11)
        String rtnIsCoupon = rtnCouponMap.get(0L);
        if (!YesNoType.isYes(rtnIsCoupon)) {
            log.info(ORDER_CREATE_STEP, "- 장바구니쿠폰 유효성 검증 실패 ... 검증값: {}", rtnIsCoupon);
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_COUPON_USE);
        }

        return cartDiscountPrice;
    }

    /**
     * 카드사 즉시할인 유효성 검사 및 가격검증
     */
    private long cardValidationCheck(OrderRequest orderRequest) {

        /* 유효성검증을위한 ParameterSetting */
        List<RemoteBenefitProd> benefitProds = new ArrayList<>();

        // 할인대상 상품 저장
        Map<String, String> allProdNoRate = new HashMap<>();
        String[] allProdNo = orderRequest.getOrderDiscountCart().getApplyProdNo().split(Delimiter.COMMA.text());
        String[] allRate = orderRequest.getOrderDiscountCart().getApplyProdRate().split(Delimiter.COMMA.text());
        for (int i = 0; i < allProdNo.length; i++) {
            Prod resultProd = orderRequest.getProduct(Long.parseLong(allProdNo[i]));
            //유효성검증을 위한 상품번호, 카테고리번호 Setting
            benefitProds.add(RemoteBenefitProd.create(resultProd.getBasic().getProdNo(), resultProd.getBasic().getLcateCd(), resultProd.getBasic().getMcateCd(), resultProd.getBasic().getScateCd(), resultProd.getBasic().getDcateCd()));
            //카드사즉시할인에서 비교할 할인율정보 저장
            allProdNoRate.put(allProdNo[i], allRate[i]);
        }

        // 장바구니할인 Validation
        RemoteBenefitRequest benefitRequest = new RemoteBenefitRequest();
        benefitRequest.setDiscountNo(orderRequest.getOrderDiscountCart().getDiscountNo());
        benefitRequest.setBenefitForOrderByProdSetDtoList(benefitProds);

        List<RemoteBenefitRequest> benefitRequests = new ArrayList<>();
        benefitRequests.add(benefitRequest);

        // 카드사즉시할인 검증
        RemoteBenefitValidRequest benefitValidRequest = benefitRequestFactory.create(orderRequest.getPaymentOrder(), benefitRequests);
        Map<Integer, Object> rtnDiscountMap = couponAdaptor.validCardDiscount(benefitValidRequest);

        // 쿠폰에서 넘어오는값과 비교하기 위해
        String methodCd = EscrowStringUtils.NVL(orderRequest.getPayment().getMethodCd());

        // 각 상품별 검증이 아닌 전체한건 검증으로 변경(2017.09.11)
        String rtnIsDiscount = ((Map<?, ?>) rtnDiscountMap.get(0)).get("isUse").toString();
        if (!YesNoType.isYes(rtnIsDiscount)) {
            log.info("[NOT_COUPON_USE] - 카드사즉시할인 유효성검증 실패 검증값:{}", EscrowStringUtils.NVL(rtnIsDiscount));
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_COUPON_USE);
        }
        if (ObjectUtils.isEmpty(rtnDiscountMap.get(orderRequest.getOrderDiscountCart().getDiscountNo()))) {
            log.info("[NOT_COUPON_USE] - 카드사즉시할인 할인번호 미존재 주문서:{}", orderRequest.getOrderDiscountCart().getDiscountNo());
            throw InvalidRequestParameterException.create(EscrowApiResult.NOT_COUPON_USE);
        }


        // 카드사즉시할인 가격검증(상품별 할인금액 검증)
        CardDiscountCheckGetDto cardDiscountCheckGetDto = (CardDiscountCheckGetDto) rtnDiscountMap.get(orderRequest.getOrderDiscountCart().getDiscountNo());
        int discountMax = cardDiscountCheckGetDto.getDiscountMax();
        int purchaseMin = cardDiscountCheckGetDto.getPurchaseMin();

        long totalCartDiscountPrice = 0L;
        for (CardDiscountInfoGetDto each : cardDiscountCheckGetDto.getDiscountInfo()) {
            int orderRate = Integer.parseInt(allProdNoRate.get(String.valueOf(each.getProdNo())));
            if (orderRate != each.getDiscountRate()) {
                log.info("[ORDER_CREATE_ERROR_5090] - 카드사즉시할인 할인율 차이 생성:{}, 주문서:{}", each.getDiscountRate(), orderRate);
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5090);
            }

            if (!StringUtils.isEmpty(each.getPaymentMethod()) && !methodCd.equals(each.getPaymentMethod())) {
                //회원이 아닌 경우 원더페이에 대한 체크를 한다
                if (orderRequest.getUser().getUserClassify() != 10 && each.getPaymentMethod().equals(Constants.WDPY)) {
                    log.info("[ORDER_CREATE_ERROR_5204] 원더페이 카드사즉시할인 유효성 체크 실패");
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5204);
                }

                // 주문서 결제수단 위메프페이 && 할인 결제수단이 카드 이면 검증 제외
                if (methodCd.equals(Constants.WDPY) && !EasyPaymentMethodCd.findByCode(each.getPaymentMethod())) {
                    log.info("[ORDER_VALIDATION_LOGIC]- WDPY_USE_CARD_COUPON 카드사할인 [결제수단 코드:{}]", each.getPaymentMethod());
                } else {
                    log.info("[ORDER_CREATE_ERROR_5202] - 카드사할인 [결제수단:{}, 주문서:{}]", each.getPaymentMethod(), methodCd);
                    throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5202);
                }
            }

            /* 해당 상품에 구매금액 (상품가 * 수량) 구한다. */
            // 해당상품 할인 금액추출
            long prodDiscountPrice = orderRequest.getOrderDiscount().stream()
                .filter(p -> !OrderDiscountType.SHIP_COUPON.getCode().equals(p.getDiscountKind()) && Objects.equals(p.getProdNo(), each.getProdNo()))
                .mapToLong(OrderDiscount::getDiscountPrice)
                .sum();

            Map<Long, TotalOrderProd> totalOrderProdMap = orderRequest.getTotalOrderPrice().getTotOrderProdMap();
            long orderPrice = totalOrderProdMap.get(each.getProdNo()).getOrderPrice() - prodDiscountPrice;
            long prodSalePriceRateAmt = DiscountCalculateRule.create(DiscountCalculateType.RATE, 0, each.getDiscountRate(), discountMax).calculate(orderPrice);

            /*
             * 1.쿠폰팝업 할인적용후 금액이 500원 미만일경우는 대상에서 제외
             * 2.쿠폰팝업 할인적용후 금액이 최소구매금액 이상일경우만 적용
             */
            if (orderPrice >= CART_DISCOUNT_APPLY_PRICE && purchaseMin <= orderPrice) {
                totalCartDiscountPrice += prodSalePriceRateAmt;
            }
        }
        return totalCartDiscountPrice;
    }
}
