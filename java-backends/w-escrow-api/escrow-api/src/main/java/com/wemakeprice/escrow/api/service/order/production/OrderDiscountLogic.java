package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponInfoCheckForOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountInfoCheckForOrderGetDto;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscountCart;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderPrice;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderProd;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.order.discount.DiscountCalculateRule;
import com.wemakeprice.order.discount.DiscountCalculateType;
import com.wemakeprice.order.discount.coupon.CouponServiceAdaptor;
import com.wemakeprice.order.product.ShipType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.AFFI_DISCOUNT;
import static com.wemakeprice.escrow.common.Constants.CARD_DISCOUNT;
import static com.wemakeprice.escrow.common.Constants.CART_COUPON;
import static com.wemakeprice.escrow.common.Constants.CART_DISCOUNT_APPLY_PRICE;
import static com.wemakeprice.escrow.common.Constants.COMMNA;
import static com.wemakeprice.escrow.common.Constants.COUPON;
import static com.wemakeprice.escrow.common.Constants.COUPON_DISCOUNT_TYPE_RATE;
import static com.wemakeprice.escrow.common.Constants.DISCOUNT;
import static com.wemakeprice.escrow.common.Constants.EMPTY_STRING;
import static com.wemakeprice.escrow.common.Constants.NONE;
import static com.wemakeprice.escrow.common.Constants.ONE;
import static com.wemakeprice.escrow.common.Constants.PROD_COUPON;
import static com.wemakeprice.escrow.common.Constants.PROD_DISCOUNT;
import static com.wemakeprice.escrow.common.Constants.SHIP_COUPON;
import static com.wemakeprice.escrow.common.Constants.SHIP_DISCOUNT;
import static com.wemakeprice.escrow.common.Constants.UNDERLINE;
import static com.wemakeprice.escrow.common.Constants.ZERO;

/**
 * Created by we on 2017- 11- 29.
 */
@Service
@Slf4j
public class OrderDiscountLogic {

    @Autowired
    private OrderCreateParamSet orderCreateParamSet;
    @Autowired
    private DataProcessService dataProcessService;
    @Autowired
    private CouponServiceAdaptor couponServiceAdaptor;

    /**
     * 장바구니 할인 처리 및 생성
     *
     * @param orderDiscountList
     * @param orderDiscountCart
     * @param purchaseNo
     * @param dbMid
     */
    public void createOrderCartDiscount(List<OrderDiscount> orderDiscountList, OrderDiscountCart orderDiscountCart,
                                        long purchaseNo, long dbMid, TotalOrderPrice totalOrderPrice) {
        if (ObjectUtils.isEmpty(orderDiscountCart) || ObjectUtils.isEmpty(orderDiscountCart.getDiscountKind()) || orderDiscountCart.getDiscountKind().equals(NONE))
            return;

        String[] allProdNo = orderDiscountCart.getApplyProdNo().split(COMMNA);

        //order_discount Table 저장정보 생성
        OrderDiscount orderDiscount = orderCreateParamSet.createOrderDiscount(
                purchaseNo, dbMid, orderDiscountCart.getDiscountKind(), orderDiscountCart.getDiscountNo(),
                orderDiscountCart.getDiscountType(), orderDiscountCart.getDiscountPrice(), orderDiscountCart.getCouponNo(),
                orderDiscountCart.getDiscountKind().equals(CARD_DISCOUNT) ? ZERO : Integer.valueOf(orderDiscountCart.getApplyProdRate()),
                orderDiscountCart.getIssueNo());
        this.couponSetting(orderDiscount, orderDiscount.getDiscountKind().split(UNDERLINE)[ONE]);
        dataProcessService.createOrderDiscount(orderDiscount);

        if (orderDiscountCart.getDiscountKind().equals(CART_COUPON)) {
            this.cartCouponDiscountProcess(orderDiscountList, orderDiscountCart, purchaseNo, orderDiscount, allProdNo, totalOrderPrice);
        } else if (orderDiscountCart.getDiscountKind().equals(CARD_DISCOUNT)) {
            this.cardDiscountProcess(orderDiscountList, orderDiscountCart, purchaseNo, orderDiscount, allProdNo, totalOrderPrice);
        }
    }

    /**
     * 장바구니쿠폰 처리
     */
    private void cartCouponDiscountProcess(List<OrderDiscount> orderDiscountList, OrderDiscountCart orderDiscountCart,
                                           long purchaseNo, OrderDiscount orderDiscount, String[] allProdNo,
                                           TotalOrderPrice totalOrderPrice) {


        String cartDiscountRate = orderDiscountCart.getApplyProdRate();
        Map<Long, TotalOrderProd> totalOrderProdMap = totalOrderPrice.getTotOrderProdMap();

        // 장바구니할인의 경우 총결제금액이 최소구매금보다 작은경우 제외
        long totalCartApplyPrice = 0L;
        Map<Long, Long> cartApplyPriceMap = new HashMap<>();

        for (int i = 0; i < allProdNo.length; i++) {
            long tempProdNo = Long.parseLong(allProdNo[i]);
            long prodDiscountPrice = 0L;
            //적용대상 상품주문금액
            long orderPrice = totalOrderProdMap.get(tempProdNo).getOrderPrice();
            //즉시할인(상품,제휴),상품쿠폰(기본,추가) 할인이 있을경우 금액 계산
            if (EscrowStringUtils.isNotEmpty(orderDiscountList)) {
                //해당상품 할인 금액추출
                prodDiscountPrice = orderDiscountList.stream().filter(p -> !p.getDiscountKind().equals(SHIP_COUPON) && p.getProdNo() == tempProdNo)
                        .mapToLong(OrderDiscount::getDiscountPrice).sum();

            }
            //해당 상품 장바구니 적용금액(주문상품금액 - 즉시할인금액 - 쿠폰할인금액)
            long cartApplyPrice = orderPrice - prodDiscountPrice;

            cartApplyPriceMap.put(tempProdNo, cartApplyPrice);
            /** 주문금액이 500원 이상인 주문총금액으로 장바구니할인 취소구매금액 체크한다 */
            if (cartApplyPrice >= CART_DISCOUNT_APPLY_PRICE) {
                totalCartApplyPrice += cartApplyPrice;
            }
        }

        //order_discount_cart테이블에 상품별 할인율 저장
        for (int i = 0; i < allProdNo.length; i++) {
            long tempProdNo = Long.parseLong(allProdNo[i]);
            //적용대상 상품주문금액
            long cartApplyPrice = cartApplyPriceMap.get(tempProdNo);
            /**
             * 1. 장바구니 할인 대상 상품금액이 500원 미만이면 대상에서 제외한다.
             * 2. 카드사 즉시할인일경우는 상품별로 최소구매금액이 안될경우 대상에서 제외한다.
             * 3. 장바구니 할인 총상품금액이 최소구매금액보다 작을경우 적용대상에서 제외한다
             */
            if (cartApplyPrice >= CART_DISCOUNT_APPLY_PRICE) {
                if (totalCartApplyPrice >= orderDiscount.getPurchaseMin()) {

                    OrderDiscountCart orderDiscountCartResult = orderCreateParamSet.createOrderDiscountCart(
                            orderDiscount.getOrderDiscountNo(), purchaseNo, allProdNo[i],
                            cartDiscountRate, 0);
                    dataProcessService.createOrderDiscountCart(orderDiscountCartResult);
                }
            }
        }
    }

    /**
     * 카드사즉시할인 처리
     */
    private void cardDiscountProcess(List<OrderDiscount> orderDiscountList, OrderDiscountCart orderDiscountCart,
                                     long purchaseNo, OrderDiscount orderDiscount, String[] allProdNo, TotalOrderPrice totalOrderPrice) {

        //카드사즉시할인처리 할인율조회
        String[] allDiscountRate = orderDiscountCart.getApplyProdRate().split(COMMNA);
        Map<Long, Long> cartApplyPriceMap = new HashMap<>();
        Map<Long, TotalOrderProd> totalOrderProdMap = totalOrderPrice.getTotOrderProdMap();

        for (int i = 0; i < allProdNo.length; i++) {
            long tempProdNo = Long.parseLong(allProdNo[i]);
            long prodDiscountPrice = 0L;
            //적용대상 상품주문금액
            long orderPrice = totalOrderProdMap.get(tempProdNo).getOrderPrice();

            //즉시할인(상품,제휴),상품쿠폰(기본,추가) 할인이 있을경우 금액 계산
            if (EscrowStringUtils.isNotEmpty(orderDiscountList)) {
                //해당상품 할인 금액추출
                prodDiscountPrice = orderDiscountList.stream().filter(p -> !p.getDiscountKind().equals(SHIP_COUPON) && p.getProdNo() == tempProdNo)
                        .mapToLong(OrderDiscount::getDiscountPrice).sum();

            }
            //해당 상품 장바구니 적용금액(주문상품금액 - 즉시할인금액 - 쿠폰할인금액)
            long cartApplyPrice = orderPrice - prodDiscountPrice;
            cartApplyPriceMap.put(tempProdNo, cartApplyPrice);
        }

        //order_discount_cart테이블에 상품별 할인율 저장
        for (int i = 0; i < allProdNo.length; i++) {
            Long tempProdNo = Long.parseLong(allProdNo[i]);
            //해당 상품 장바구니 적용금액(주문상품금액 - 즉시할인금액 - 쿠폰할인금액)
            long cartApplyPrice = cartApplyPriceMap.get(tempProdNo);
            //장바구니 할인금액 계산
            long cartDiscountPrice = this.cartDiscountPrice(cartApplyPrice, orderDiscount.getDiscountType(), orderDiscount.getDiscountPrice(),
                    Integer.parseInt(allDiscountRate[i]), orderDiscount.getDiscountMax());
            /**
             * 1. 장바구니 할인 대상 상품금액이 500원 미만이면 대상에서 제외한다.
             * 2. 카드사 즉시할인일경우는 상품별로 최소구매금액이 안될경우 대상에서 제외한다.
             * 3. 장바구니 할인 총상품금액이 최소구매금액보다 작을경우 적용대상에서 제외한다
             */
            if (cartApplyPrice >= CART_DISCOUNT_APPLY_PRICE) {
                if (cartApplyPrice >= orderDiscount.getPurchaseMin()) {
                    OrderDiscountCart orderDiscountCartResult = orderCreateParamSet.createOrderDiscountCart(
                            orderDiscount.getOrderDiscountNo(), purchaseNo, allProdNo[i],
                            allDiscountRate[i], cartDiscountPrice);

                    dataProcessService.createOrderDiscountCart(orderDiscountCartResult);
                }
            }
        }
    }


    /**
     * 1. 배송비 쿠폰 저장
     * 2. 배송비즉시할인 저장
     *
     * @param bundle
     * @param purchase
     * @param orderDiscountList
     * @param dbMid
     */
    public void createShipCoupon(Bundle bundle, Purchase purchase, List<OrderDiscount> orderDiscountList, long dbMid, Map<Long, Prod> prodMapApi) {

        /** 배송비쿠폰 저장 및 사용처리 **/
        if (!EscrowStringUtils.isEmpty(orderDiscountList)) {
            for (OrderDiscount orderDiscount : orderDiscountList) {
                if (orderDiscount.getDiscountKind().equals(SHIP_COUPON)) {
                    //동일한 배송정책만
                    if (bundle.getShipPolicyNo().equals(orderDiscount.getShipPolicyNo())) {
                        //해당 Bundle에 있는 상품번호 추출
                        String bundleProdList = bundle.getOrderProdList().stream().map(x -> Long.toString(x.getProdNo())).collect(Collectors.joining("_"));
                        //해당 번들에 있는 상품번호와 과 할인받은 상품번호가 동일할 경우만 할인정보 저장
                        if (orderDiscount.getShipProdNo().equals(bundleProdList)) {
                            orderDiscount.setBundleNo(bundle.getBundleNo());
                            orderDiscount.setPurchaseNo(purchase.getPurchaseNo());
                            orderDiscount.setMid(dbMid);
                            //배송비 쿠폰 DB정보 추가 저장은 Validation에서 수행함.(2018.01.09)
                            dataProcessService.createOrderDiscount(orderDiscount);
                        }
                    }
                }
            }
        }

        /** 배송비즉시할인 저장 **/
        int discountNo = 0;
        long discountPrice = 0;
        if (bundle.getShipPolicyNo().split(UNDERLINE).length > ONE) {
            //배송비즉시할인 묶음배송처리
            long salePriceSum = 0;
            //묶음배송에 대한 상품합계금액 계산 (일반배송도 포함)
            Prod resultProd = new Prod();
            for (OrderProd orderProd : bundle.getOrderProdList()) {
                resultProd = prodMapApi.get(orderProd.getProdNo());
                salePriceSum += orderProd.getProdPrice() * orderProd.getProdQty();
            }
            discountNo = Integer.parseInt(bundle.getShipPolicyNo().split(UNDERLINE)[ONE]);
            //배송정책이 무료일경우
            if (ShipType.FREE.getCode().equals(resultProd.getShip().getShipType())) {
                discountPrice = resultProd.getShip().getOriginShipFee();
            } else if (ShipType.COND.getCode().equals(resultProd.getShip().getShipType())) {
                if (resultProd.getShip().getFreeCondition() <= salePriceSum) {
                    discountPrice = resultProd.getShip().getOriginShipFee();
                }
            }

            /** 배송지즉시할인 적용시 구매금액이 조건부금액보다 클경우만 저장
             *  조건부금액이 0일경우는 제한 없음
             **/
            if (resultProd.getShip().getFreeCondition() <= salePriceSum || resultProd.getShip().getFreeCondition() == 0) {
                //배송비즉시할인 정보Setting 및 저장
                OrderDiscount shipFeeOrderDiscount = orderCreateParamSet.createOrderDiscount(purchase.getPurchaseNo(), dbMid, SHIP_DISCOUNT, discountNo,
                        COUPON_DISCOUNT_TYPE_RATE, discountPrice,
                        ZERO, ZERO, ZERO);
                shipFeeOrderDiscount.setBundleNo(bundle.getBundleNo());
                Map<String, Object> discountMap = this.couponSetting(shipFeeOrderDiscount, DISCOUNT);
                DiscountInfoCheckForOrderGetDto discount = (DiscountInfoCheckForOrderGetDto) discountMap.get(DISCOUNT);
                shipFeeOrderDiscount.setDiscountType(discount.getDiscountType());
                dataProcessService.createOrderDiscount(shipFeeOrderDiscount);
            }
        }
    }


    /**
     * 상품쿠폰, 즉시할인 정보를 저장 합니다.
     *
     * @param bundleList
     * @param purchase
     * @param orderDiscountList
     * @param dbMid
     */
    public void createOrderDiscount(List<Bundle> bundleList, Purchase purchase, List<OrderDiscount> orderDiscountList, long dbMid) {
        for (Bundle bundle : bundleList) {
            for (OrderProd orderProd : bundle.getOrderProdList()) {
                this.createOrderDiscountProcess(orderProd, purchase.getPurchaseNo(), orderDiscountList, dbMid, purchase.getTotProdPrice());
            }
        }
    }

    /**
     * 상품쿠폰, 즉시할인 정보를 저장 합니다.
     *
     * @param orderProd
     * @param purchaseNo
     * @param orderDiscountList
     * @param dbMid
     * @param totProdPrice
     */
    private void createOrderDiscountProcess(OrderProd orderProd, long purchaseNo, List<OrderDiscount> orderDiscountList, long dbMid, long totProdPrice) {
        if (EscrowStringUtils.isEmpty(orderDiscountList)) return;
        long bundleNo = orderProd.getBundleNo();
        // 쿠폰,할인 유효성 검사
        for (OrderDiscount orderDiscount : orderDiscountList) {
            //상품쿠폰, 상품즉시할인, 제휴즉시할인 처리
            if ((orderDiscount.getProdNo() != null && orderDiscount.getProdNo() == orderProd.getProdNo())
                    && (orderDiscount.getDiscountKind().equals(PROD_COUPON) || orderDiscount.getDiscountKind().equals(AFFI_DISCOUNT)
                    || orderDiscount.getDiscountKind().equals(PROD_DISCOUNT))) {

                orderDiscount.setOrderNo(orderProd.getOrderNo());
                orderDiscount.setPurchaseNo(purchaseNo);
                orderDiscount.setBundleNo(bundleNo);
                orderDiscount.setMid(dbMid);

                // 최소구매금액이 존재하면서, 최소구매금액보다 총상품가격이 작은경우
                if (orderDiscount.getPurchaseMin() != ZERO && totProdPrice < orderDiscount.getPurchaseMin()) {
                    throw InvalidRequestParameterException.create(EscrowApiResult.UNDER_MIN_DISCOUNT_PRICE);
                }

                /** 상품쿠폰,즉시할인 정보를 DB에 저장합니다 **/
                dataProcessService.createOrderDiscount(orderDiscount);
            }
        }
    }

    /**
     * 쿠폰정보 / 즉시할인정보 DB조회하여 세팅 한다.
     *
     * @param orderDiscount
     * @param discountKind
     * @return
     */
    public Map<String, Object> couponSetting(OrderDiscount orderDiscount, String discountKind) {

        Map<String, Object> rtnMap = new HashMap<>();
        CouponInfoCheckForOrderGetDto coupon = new CouponInfoCheckForOrderGetDto();
        DiscountInfoCheckForOrderGetDto discount = new DiscountInfoCheckForOrderGetDto();

        switch (discountKind) {
            /** 쿠폰 DB정보 조회 **/
            case COUPON:
                coupon = couponServiceAdaptor.getCoupon(orderDiscount.getCouponNo(), orderDiscount.getIssueNo());
                if (EscrowStringUtils.isEmpty(coupon)) {
                    throw InvalidRequestParameterException.create(EscrowApiResult.NOT_COUPON_USE);
                }
                orderCreateParamSet.setOrderDiscount(orderDiscount, coupon.getDiscountRate(), coupon.getDiscountMax(), coupon.getPurchaseMin(),
                        coupon.getWmpChargeRate(), coupon.getSellerChargeRate(), coupon.getCardChargeRate(), coupon.getApplyType(),
                        coupon.getIsSupportWmp(), EMPTY_STRING, coupon.getIsSupportWmpExcept());
                break;

            /** 즉시할인 DB정보 조회 **/
            case DISCOUNT:
                discount = couponServiceAdaptor.getDiscount(orderDiscount.getDiscountNo());
                if (EscrowStringUtils.isEmpty(discount)) {
                    throw InvalidRequestParameterException.create(EscrowApiResult.NOT_COUPON_USE);
                }
                orderCreateParamSet.setOrderDiscount(orderDiscount, discount.getDiscountRate(), discount.getDiscountMax(), discount.getPurchaseMin(),
                        discount.getWmpChargeRate(), discount.getSellerChargeRate(), discount.getCardChargeRate(), EMPTY_STRING, discount.getIsSupportWmp(), discount.getProvider(), discount.getIsSupportWmpExcept());
                if (DiscountCalculateType.PRICE == discount.getDiscountCalculateType()) {
                    orderDiscount.setDiscountUnitPrice((long) discount.getDiscountPrice());
                }
                break;
        }

        /** 쿠폰/즉시할인 부담주체별 금액 계산 **/
        OrderLogicUtil.couponDiscountRateDivision(orderDiscount.getDiscountPrice(), orderDiscount.getWmpChargeRate(),
                orderDiscount.getSellerChargeRate(), orderDiscount.getCardChargeRate(), orderDiscount);

        rtnMap.put(COUPON, coupon);
        rtnMap.put(DISCOUNT, discount);
        return rtnMap;

    }

    /**
     * 장바구니 할인 상품별 할인율 계산
     *
     * @param salePriceSum
     * @param discountType
     * @param discountPrice
     * @param discountRate
     * @param discountMax
     * @return
     */
    private long cartDiscountPrice(long salePriceSum, String discountType, Long discountPrice, int discountRate, int discountMax) {
        return DiscountCalculateRule.create(DiscountCalculateType.fromCode(discountType), discountPrice != null ? discountPrice.intValue() : 0, discountRate, discountMax)
                .calculate(salePriceSum);
    }

}
