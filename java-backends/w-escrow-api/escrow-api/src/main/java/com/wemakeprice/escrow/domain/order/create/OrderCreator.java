package com.wemakeprice.escrow.domain.order.create;

import com.wemakeprice.escrow.api.service.order.production.GiftLogic;
import com.wemakeprice.escrow.api.service.order.production.LocalProdOrderLogic;
import com.wemakeprice.escrow.api.service.order.production.OrderBundleLogic;
import com.wemakeprice.escrow.api.service.order.production.OrderDiscountLogic;
import com.wemakeprice.escrow.api.service.order.production.OrderItemLogic;
import com.wemakeprice.escrow.api.service.order.production.OrderPaymentLogic;
import com.wemakeprice.escrow.api.service.order.production.OrderPointLogic;
import com.wemakeprice.escrow.api.service.order.production.OrderProdLogic;
import com.wemakeprice.escrow.api.service.order.production.OrderProdOptLogic;
import com.wemakeprice.escrow.api.service.order.production.OrderProductionLogic;
import com.wemakeprice.escrow.api.service.order.production.OrderPromotionLogic;
import com.wemakeprice.escrow.api.service.order.production.OrderTicketLogic;
import com.wemakeprice.escrow.api.service.order.production.PurchaseMartLogic;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.pg.PgReturn;
import com.wemakeprice.order.create.payment.PaymentTransactionService;
import com.wemakeprice.order.discount.coupon.CouponServiceAdaptor;
import com.wemakeprice.order.shipping.ShippingService;
import com.wmp.point.adapter.UseTransactionData;
import com.wmp.point.dto.UsePointDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import static com.wemakeprice.escrow.common.Constants.PG_RESULT_CODE_SUCCESS;
import static com.wemakeprice.order.LogMarker.ORDER_CREATE_STEP;

@Slf4j
@RequiredArgsConstructor
@Component
public class OrderCreator {

    private final OrderPaymentLogic orderPaymentLogic;
    private final PurchaseMartLogic purchaseMartLogic;
    private final OrderDiscountLogic orderDiscountLogic;
    private final LocalProdOrderLogic localProdOrderLogic;
    private final OrderBundleLogic orderBundleLogic;
    private final OrderTicketLogic orderTicketLogic;
    private final OrderProdLogic orderProdLogic;
    private final OrderProdOptLogic orderProdOptLogic;
    private final OrderItemLogic orderItemLogic;
    private final OrderPromotionLogic orderPromotionLogic;
    private final ShippingService shippingService;
    private final OrderProductionLogic orderProductionLogic;
    private final OrderPointLogic orderPointLogic;
    private final GiftLogic giftLogic;
    private final PaymentTransactionService paymentTransactionService;
    private final UserInfoService userInfoService;
    private final CouponServiceAdaptor couponServiceAdaptor;
    private final TotalPriceChecker totalPriceChecker;

    public void persist(OrderRequest request) throws Exception {

        /*
         * 주문생성시 필요한 테이블을 적재하는 순서입니다
         * 하기 순서를 임의로 변경할경우 테이블간에 연결되는 PK 값이 없는 현상이 발생하게 되어
         * 오류가 발생합니다
         */
        /* 결제 저장 (payment_seed)- key 값 payment_no 위해 먼저 저장 */
        PaymentOrder paymentOrder = request.getPaymentOrder();

        log.info(ORDER_CREATE_STEP, "STEP-10000_createPaymentSeed");

        orderPaymentLogic.createPaymentSeed(request);

        /* 구매정보(purchase) 저장 포인트사용Key 값을 위해 */
        orderPaymentLogic.createPurchase(request);

        /* 결제 관련 테이블 저장 */
        orderPaymentLogic.createPayment(paymentOrder, paymentOrder.getPaymentSeed().getPaymentNo(), request.getMid(), request.getProducts().getValues());

        /* 구매 시점 사용자 정보 스냅샷 저장 */
        orderPaymentLogic.createPurchaseUserSnapshot(paymentOrder.getPurchase(), request.getMembership());

        /* 마트정보(purchaseMart) 저장 */
        if (paymentOrder.getPurchaseMart() != null && StringUtils.hasText(paymentOrder.getPurchaseMart().getBranchId())) {
            log.info(ORDER_CREATE_STEP, "[ORDER_CREATE_STEP] STEP-13100_createPurchaseMart");
            purchaseMartLogic.createPurchaseMart(paymentOrder.getPurchaseMart(), paymentOrder.getPurchase().getPurchaseNo());
        }

        /* 장바구니 할인 저장 */
        couponServiceAdaptor.use(request);
        orderDiscountLogic.createOrderCartDiscount(paymentOrder.getOrderDiscount(),
                paymentOrder.getOrderDiscountCart(), paymentOrder.getPurchase().getPurchaseNo(), request.getMid(), request.getTotalOrderPrice());

        /* 지역상품인경우, Bundle 데이터 분할 */
        localProdOrderLogic.setLocalProdBundleList(paymentOrder, request.getPurchaseProdType());

        /* 주문관련 테이블 저장-묶음정보 저장 */
        //TODO coupon use
        orderBundleLogic.createBundle(paymentOrder, request.getMid(), request.getProdMapApi());

        /* 주문관련 테이블 저장 - 상품정보 저장 */
        orderProdLogic.createOrderProd(request);

        /* 주문관련 테이블 저장 - 상품쿠폰,즉시할인 저장 */
        orderDiscountLogic.createOrderDiscount(paymentOrder.getBundleList(), paymentOrder.getPurchase(), paymentOrder.getOrderDiscount(), request.getMid());

        /* 주문관련 테이블 저장 - 상품옵션정보 저장 */
        orderProdOptLogic.createOrderProdOpt(paymentOrder.getBundleList(), request.getProdMapApi());

        /* 티켓 주문관련 테이블 저장 */
        orderTicketLogic.createOrderTicket(paymentOrder, request.getProdMapApi(), request.getWasOrderDt(), request.getPurchaseProdType());

        /* 주문관련 테이블 저장 - 자재정보 생성 */
        orderItemLogic.createOrderItem(paymentOrder.getBundleList(), request.getProdMapApi());

        /* 배송정보 저장 */
        shippingService.create(request);

        if (!request.getPurchaseProdType().isContainMartProd()) {
            /* 재고검증 */
            orderProductionLogic.stockManager(paymentOrder.getBundleList());
        }

        /* 프로모션관련 테이블 저장 */
        orderPromotionLogic.createOrderPromotion(paymentOrder.getBundleList(), request.getProdMapApi());

        /* 포인트 사용 */
        UseTransactionData useTransactionData = orderPointLogic.usePointProcess(
                request.getMid(), paymentOrder.getPaymentSeed().getPointAmount(), paymentOrder.getPurchase().getPurchaseNo());

        UsePointDTO usePointDTO = null;
        // 포인트 존재시 포인트 Commit 정보 Update
        if (useTransactionData != null) {
            usePointDTO = orderPointLogic.userPointCommit(useTransactionData);
            request.getTotalOrderPrice().setTotPointPrice(Long.parseLong(usePointDTO.getUsedPrice()));
        }
        // 포인트 객체 저장(포인트 취소시 사용)
        paymentOrder.setUseTransactionData(useTransactionData);
        paymentOrder.setUsePointDTO(usePointDTO);

        paymentOrder.setParentMethod();

        /* 최종결제금액 비교 */
        totalPriceChecker.check(paymentOrder, request.getTotalOrderPrice());

        log.info(ORDER_CREATE_STEP, ">>> PG 승인 요청 ");
        PgReturn pgReturn = paymentTransactionService.approve(request);
        paymentOrder.setPgReturn(pgReturn);
        request.setPgApproved(true);

        /* 업데이트 할 결제 데이터 생성 */
        orderProductionLogic.createPaymentData(request, usePointDTO);
        // PG 승인 정상 및 포인트 결제 100%일 경우만 수행
        if ((paymentOrder.getPgReturn() != null && PG_RESULT_CODE_SUCCESS.equals(paymentOrder.getPgReturn().getReceiveCd()))
                || paymentOrder.getPurchase().getTotPaymentPrice() == paymentOrder.getPurchase().getPointPaymentPrice()) {
            orderProductionLogic.orderResultProcess(paymentOrder);
        }

        log.info(ORDER_CREATE_STEP, ">>> PG 승인 종료 \n 주문생성_JSON_PG_RETURN=[{}]", paymentOrder.getPgReturn());

        /* 선물하기 데이터 저장 */
        giftLogic.createGift(paymentOrder.getGift(), paymentOrder.getPurchase(), paymentOrder.getShippingAddress());

        /* 결제완료이고, 안심번번호 사용할경우 안심번호 저장 */
        if (paymentOrder.getPayment().getPaymentStatus().equals(PaymentStatus.F3)) {
            log.info(ORDER_CREATE_STEP, "안심번호 신청여부 : {}", paymentOrder.getShippingAddress().getSafetyNoUseYn());
            if (Constants.Y.equalsIgnoreCase(paymentOrder.getShippingAddress().getSafetyNoUseYn())) {
                /* 안심번호 설정 */
                orderProductionLogic.setSafetyIssue(paymentOrder.getPurchase().getPurchaseNo(), paymentOrder.getBundleList());
            }
        }

        // 개인통관고유부호가 있는 경우 업데이트 한다.
        if (StringUtils.hasText(paymentOrder.getPersonalOverseaNo())) {
            try {
                userInfoService.modifyPersonalOverseaNo(paymentOrder.getPersonalOverseaNo(), request.getMid());
            } catch (Exception e) {
                //에러 발생 시 주문에 영향을 받지 않게 한다
                log.error(e.getMessage(), e);
            }
        }
    }
}
