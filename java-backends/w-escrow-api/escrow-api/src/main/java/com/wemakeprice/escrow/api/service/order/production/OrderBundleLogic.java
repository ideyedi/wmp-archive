package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Ship;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.order.product.ShipType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static com.wemakeprice.escrow.common.Constants.ONE;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_TI;
import static com.wemakeprice.escrow.common.Constants.SHIP_AREA_TYPE_JEJU;
import static com.wemakeprice.escrow.common.Constants.SHIP_AREA_TYPE_REMOTE;
import static com.wemakeprice.escrow.common.Constants.SHIP_COUPON;
import static com.wemakeprice.escrow.common.Constants.UNDERLINE;
import static com.wemakeprice.escrow.common.Constants.Y;
import static com.wemakeprice.escrow.common.Constants.ZERO;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_E;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_SHIP_TYPE_WHOLE;

/**
 * Created by we on 2017- 11- 29.
 */
@Slf4j
@Service
public class OrderBundleLogic {
    @Autowired
    private DataProcessService dataProcessService;
    @Autowired
    private OrderDiscountLogic orderDiscountLogic;

    /**
     * 8. 주문 관련 테이블 저장
     * bundle(묶음배송) 단위별 정보 저장
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createBundle(PaymentOrder paymentOrder, long dbMid, Map<Long, Prod> prodMapApi) {

        List<Bundle> bundleList = paymentOrder.getBundleList();
        List<OrderDiscount> orderDiscountList = paymentOrder.getOrderDiscount();
        Purchase purchase = paymentOrder.getPurchase();
        ShippingAddress shippingAddress = paymentOrder.getShippingAddress();

        if (EscrowStringUtils.isEmpty(bundleList)){
            throw InvalidRequestParameterException.create(EscrowApiResult.INVALID_REQUEST_PARAMETER);
        }
        purchase.setTotShipPrice(ZERO);
        purchase.setTotShipDiscount(0L);

        for (Bundle bundle : bundleList) {
            bundle.setPurchaseNo(purchase.getPurchaseNo());
            Prod prodApi = prodMapApi.get(bundle.getOrderProdList().get(0).getProdNo());
            this.createBundleProcess(prodApi, purchase, bundle, orderDiscountList, shippingAddress.getShipAreaType());
            //배송비쿠폰정보 저장 및 사용처리
            orderDiscountLogic.createShipCoupon(bundle, purchase, orderDiscountList, dbMid, prodMapApi);
        }
        //purchase 정보 Update
        dataProcessService.updatePurchase(purchase);
    }

    /**
     * 묶음배송 정보 저장 및 배송비 계산
     * @param prodApi
     * @param purchase
     * @param bundle
     * @param orderDiscountList
     */
    private void createBundleProcess(Prod prodApi, Purchase purchase, Bundle bundle, List<OrderDiscount> orderDiscountList, String shipAreaType) {

        Ship shipApi = prodApi.getShip();
        Basic basic = prodApi.getBasic();
        if (shipApi.getShipPolicyNo().equals(bundle.getShipPolicyNo())) {
            bundle.setShipType(shipApi.getOriginShipType());
            bundle.setOriginalShipPrice(shipApi.getOriginShipFee());
            bundle.setShipFee(shipApi.getOriginShipFee());
            bundle.setShipPrice(shipApi.getShipFee());
            bundle.setFreeCondition((int)shipApi.getFreeCondition());
            bundle.setClaimShipFee(shipApi.getClaimShipFee());
            bundle.setReleaseDay(shipApi.getReleaseDay()); //출고기한 시간 저장
            bundle.setReleaseTime(shipApi.getReleaseTime() != null ? shipApi.getReleaseTime() : 0);
            bundle.setHolidayExceptionYn(shipApi.getHolidayExceptYn());
            bundle.setShipArea(shipApi.getShipArea()); // 배송가능지역
            bundle.setShipAreaType(shipAreaType);// 배송지 지역유형

            /**
             * 1. 상품유형 e티켓상품이 아니면서
             * 2. 배송가능지역 전국이면서 제주배송비 or 도서산간배송비 > 0 이고,
             * 3. 묶음 상품금액 + 일반배송비 > 0
             * 착불인경우 결제하지 않지만 일반배송비와 마찬가지로 추가배송비를 적재한다
             */
            if(!ORDER_PROD_PROD_TYPE_E.equals(basic.getProdType()) && (ORDER_PROD_SHIP_TYPE_WHOLE.equals(shipApi.getShipArea()) && (shipApi.getJejuShipFee() > 0 || shipApi.getIslandMountainShipFee() > 0)) &&
                    (bundle.getBundlePrice() + bundle.getOriginalShipPrice() > 0)) {
                // 배송지가 도서산간인 경우, 추가 배송비정책비 설정
                if(SHIP_AREA_TYPE_REMOTE.equals(shipAreaType)){
                    bundle.setAddShipFee(shipApi.getIslandMountainShipFee());
                }else if(SHIP_AREA_TYPE_JEJU.equals(shipAreaType)){
                    bundle.setAddShipFee(shipApi.getJejuShipFee());
                }
                bundle.setAddShipPrice(bundle.getAddShipFee()); // 추가배송비 설정
            }

            // 원배송비와 할인적용된 배송비금액과 다른경우,
            if (shipApi.getOriginShipFee() != shipApi.getShipFee()) {
                bundle.setDiscountPrice((int) (shipApi.getOriginShipFee() - shipApi.getShipFee()));
                bundle.setShipPrice(bundle.getOriginalShipPrice() - bundle.getDiscountPrice());
            }
            this.orderDiscountListSetting(orderDiscountList, bundle);

            //묶음배송 상품구매금액
            long bundlePrice = bundle.getBundlePrice();


            // 조건부 무료 배송
            if (shipApi.getShipPolicyNo().split(UNDERLINE).length == ONE
                    && (shipApi.getOriginFreeCondition() != ZERO)
                    && (shipApi.getOriginFreeCondition() <= bundlePrice)) {
                bundle.setShipPrice(0);
                bundle.setOriginalShipPrice(0);
                bundle.setDiscountPrice(0);
            }

            //배송비 즉시할인 할인금액 계산
            if (shipApi.getShipPolicyNo().split(UNDERLINE).length > ONE
                    && shipApi.getFreeCondition() > ZERO
                    && bundlePrice >= shipApi.getFreeCondition()) {
                bundle.setDiscountPrice((int) bundle.getShipPrice());
                bundle.setShipPrice(ZERO);
            }

            // 배송비 착불 계산
            if ("N".equals(bundle.getPrepaymentYn())) {
                bundle.setDiscountPrice(0);
            } else {
                // 차등여부에 의해서 배송비 재계산(합포장)
                this.shipFeeDiffQtyShipCalculate(bundle, purchase, bundlePrice);
                purchase.setTotShipDiscount(purchase.getTotShipDiscount() + bundle.getDiscountPrice());
            }

            // 티켓상품인경우, 배송방법 e-Ticket발급으로 변경
            if(ORDER_PROD_PROD_TYPE_E.equals(basic.getProdType())) {
                bundle.setShipMethod(PROD_SHIP_METHOD_TI);
            }

            dataProcessService.createBundle(bundle);
        }
    }

    /**
     * 차등수량 계산 방식 변경 (2017.10.25)
     * @param bundle
     * @param purchase
     * @param bundlePrice
     */
    private void shipFeeDiffQtyShipCalculate(Bundle bundle, Purchase purchase, long bundlePrice) {

        // 차등수량여부
        if (bundle.getDiffYn().equals(Y)) {
            //차등수량은 묶음배송이 불가하여 bundle에서 계산이 가능함.
            int prodQty = OrderLogicUtil.selectOrderProdQty(bundle);    //주문상품 수량
            int diffCount = bundle.getDiffCount();                      //차등수량 갯수
            long diffShipFee;       // 차등수량 일반 배송비
            long diffAddShipFee;    // 차등수량 추가 배송비

            int diffQuota = prodQty / diffCount;
            int diffRemain = prodQty % diffCount;

            if (diffRemain == 0L) {
                diffShipFee = bundle.getShipFee() * diffQuota;
                diffAddShipFee = bundle.getAddShipFee() * diffQuota;
            } else {
                diffShipFee = bundle.getShipFee() + (bundle.getShipFee() * diffQuota);
                diffAddShipFee = bundle.getAddShipFee() + (bundle.getAddShipFee() * diffQuota);
            }
            bundle.setShipPrice(diffShipFee - bundle.getDiscountPrice());
            bundle.setAddShipPrice(diffAddShipFee);
            bundle.setOriginalShipPrice(diffShipFee);
            purchase.setTotShipPrice(purchase.getTotShipPrice() + diffShipFee + diffAddShipFee);
        } else {
            //선불에 대해서만 합산한다.
            if (bundle.getPrepaymentYn().equals(Y)) {
                //배송유형 조건부무료 배송일경우
                if (ShipType.COND.getCode().equals(bundle.getShipType())) {
                    //상품 구매금액이 조건부 배송금액보다 작을경우 배송비 합산처리
                    if (bundlePrice < bundle.getFreeCondition()) {
                        purchase.setTotShipPrice(purchase.getTotShipPrice() + bundle.getOriginalShipPrice());
                    } else {
                        //조건부무료배송에 해당하나 배송비즉시할인일경우는 원금액을 변경 안한다.
                        if (bundle.getShipPolicyNo().split(UNDERLINE).length != ONE) {
                            //배송비즉시할인일경우 배송비 합산처리
                            purchase.setTotShipPrice(purchase.getTotShipPrice() + bundle.getOriginalShipPrice());
                            bundle.setShipPrice(ZERO);
                        }
                    }
                    //그외에 유형(유료,무료)는 배송비 합산처리
                } else {
                    purchase.setTotShipPrice(purchase.getTotShipPrice() + bundle.getOriginalShipPrice());
                }

                // 추가배송비 합산
                purchase.setTotShipPrice(purchase.getTotShipPrice() + bundle.getAddShipPrice());
            }
        }
        log.info("[ORDER_CREATE_INFO] shipFeeDiffQtyShipCalculate 배송비 계산 bundle :{}", bundle);
    }

    /**
     * 배송비 할인금액, 배송비결제금액 세팅
     */
    private void orderDiscountListSetting(List<OrderDiscount> orderDiscountList, Bundle bundle) {
        if (!EscrowStringUtils.isEmpty(orderDiscountList)) {
            for (OrderDiscount orderDiscount : orderDiscountList) {
                if (orderDiscount.getDiscountKind().equals(SHIP_COUPON)) {
                    if (bundle.getShipPolicyNo().equals(orderDiscount.getShipPolicyNo())) {
                        orderDiscountListSettingDetail(orderDiscount, bundle);
                    }

                }
            }
        }
    }

    /**
     * 동일한 배송정책에서 대상 해당하는 상품에 대해서만 할인금액 처리를 합니다.
     * @param orderDiscount
     * @param bundle
     */
    private void orderDiscountListSettingDetail(OrderDiscount orderDiscount, Bundle bundle) {
        boolean result = false;
        String[] shipProdNo = orderDiscount.getShipProdNo().split(UNDERLINE);
        for (int i = 0; i < shipProdNo.length; i++) {
            for (OrderProd orderProd : bundle.getOrderProdList()) {
                if (shipProdNo[i].equals(String.valueOf(orderProd.getProdNo()))) {
                    bundle.setDiscountPrice(bundle.getDiscountPrice() + orderDiscount.getDiscountPrice());
                    bundle.setShipPrice(bundle.getShipPrice() - orderDiscount.getDiscountPrice());
                    result = true;
                }
            }
            if (result) break;
        }
    }
}
